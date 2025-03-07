package comp3350.gymbuddy.persistence.hsqldb;

import androidx.annotation.NonNull;

import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.WorkoutItem;
import comp3350.gymbuddy.objects.WorkoutProfile;
import comp3350.gymbuddy.objects.WorkoutSession;
import comp3350.gymbuddy.persistence.PersistenceManager;
import comp3350.gymbuddy.persistence.exception.DBException;
import comp3350.gymbuddy.persistence.interfaces.IWorkoutSessionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkoutSessionHSQLDB implements IWorkoutSessionDB {
    @Override
    @NonNull
    public List<WorkoutSession> getAll() throws DBException {
        List<WorkoutSession> workoutSessions = new ArrayList<>();

        String query = "SELECT * FROM workout_session";

        try (Connection conn = HSQLDBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                workoutSessions.add(extractWorkoutSession(rs));
            }
        } catch (SQLException e) {
            throw new DBException("Failed to load workout sessions.");
        }

        return workoutSessions;
    }

    @Override
    public WorkoutSession getWorkoutSessionByid(int id) throws DBException {
        WorkoutSession workoutSession = null;

        String query = "SELECT * FROM workout_session WHERE session_id = ?";

        try (Connection conn = HSQLDBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    workoutSession = extractWorkoutSession(rs);
                }
            }
        } catch (SQLException e) {
            throw new DBException("Failed to load workout session");
        }

        return workoutSession;
    }

    @Override
    public void saveWorkoutSession(WorkoutSession session) throws DBException {
        if (session == null) {
            throw new DBException("Cannot save null workout session");
        }
        
        Connection conn = null;
        try {
            conn = HSQLDBHelper.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Save or update the workout session
            if (session.getId() > 0) {
                // Update existing session
                updateWorkoutSession(conn, session);
            } else {
                // Insert new session
                insertWorkoutSession(conn, session);
            }
            
            // Save all workout items
            saveWorkoutItems(conn, session);
            
            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            // Rollback on error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    throw new DBException("Failed to rollback transaction: " + rollbackEx.getMessage());
                }
            }
            throw new DBException("Failed to save workout session: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    System.err.println("Failed to close connection: " + closeEx.getMessage());
                }
            }
        }
    }

    @Override
    public List<WorkoutSession> search(String searchString) throws DBException {
        List<WorkoutSession> results = new ArrayList<>();
        
        // If search string is null or empty, return empty list
        if (searchString == null || searchString.isEmpty()) {
            return results;
        }
        
        // Query to search workout sessions
        // This is a simple implementation - you might want to customize the search criteria
        // to search by date, profile name, etc.
        String query = "SELECT s.* FROM workout_session s " +
                       "LEFT JOIN workout_profile p ON s.profile_id = p.profile_id " +
                       "WHERE CAST(s.start_time AS VARCHAR) LIKE ? OR " +
                       "CAST(s.end_time AS VARCHAR) LIKE ? OR " +
                       "p.profile_name LIKE ?";
        
        try (Connection conn = HSQLDBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            String searchPattern = "%" + searchString + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(extractWorkoutSession(rs));
                }
            }
        } catch (SQLException e) {
            throw new DBException("Failed to search workout sessions: " + e.getMessage());
        }
        
        return results;
    }

    @NonNull
    private WorkoutSession extractWorkoutSession(ResultSet rs) throws SQLException {
        int sessionId = rs.getInt("session_id");
        long startTime = rs.getLong("start_time");
        long endTime = rs.getLong("end_time");
        int profileId = rs.getInt("profile_id");

        // Fetch associated WorkoutProfile
        WorkoutProfile profile = PersistenceManager.getWorkoutDB(true).getWorkoutProfileById(profileId);

        // Fetch all session items related to this session
        List<WorkoutItem> workoutItems = getWorkoutItemsBySessionId(sessionId);

        return new WorkoutSession(sessionId, startTime, endTime, workoutItems, profile);
    }

    @NonNull
    private WorkoutItem extractSessionItem(ResultSet rs) throws SQLException {
        int exerciseId = rs.getInt("exercise_id");
        int reps = rs.getInt("reps");
        double weight = rs.getDouble("weight");
        double time = rs.getDouble("duration");

        Exercise exercise = PersistenceManager.getExerciseDB(true).getExerciseByID(exerciseId);

        return new WorkoutItem(exercise, 1, reps, weight, time); // Each item represents only one set.
    }

    @NonNull
    private List<WorkoutItem> getWorkoutItemsBySessionId(int id) throws DBException {
        List<WorkoutItem> workoutItems = new ArrayList<>();

        String query = "SELECT * FROM session_item WHERE profile_id = ?";

        try (Connection conn = HSQLDBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    workoutItems.add(extractSessionItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DBException("Failed to load workout exercises.");
        }

        return workoutItems;
    }

    /**
     * Update an existing workout session in the database
     */
    private void updateWorkoutSession(Connection conn, WorkoutSession session) throws SQLException {
        String query = "UPDATE workout_session SET start_time = ?, end_time = ?, profile_id = ? WHERE session_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setLong(1, session.getStartTime());
            stmt.setLong(2, session.getEndTime());
            stmt.setInt(3, session.getWorkoutProfile().getId());
            stmt.setInt(4, session.getId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Updating workout session failed, no rows affected.");
            }
        }
    }

    /**
     * Insert a new workout session into the database
     */
    private void insertWorkoutSession(Connection conn, WorkoutSession session) throws SQLException {
        String query = "INSERT INTO workout_session (start_time, end_time, profile_id) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, session.getStartTime());
            stmt.setLong(2, session.getEndTime());
            stmt.setInt(3, session.getWorkoutProfile().getId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Creating workout session failed, no rows affected.");
            }
            
            // Get the generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int newId = generatedKeys.getInt(1);
                    // Set the ID in the session object
                    session.setId(newId);
                } else {
                    throw new SQLException("Creating workout session failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Save all workout items for a session
     */
    private void saveWorkoutItems(Connection conn, WorkoutSession session) throws SQLException, DBException {
        // First delete any existing items for this session
        String deleteQuery = "DELETE FROM session_item WHERE session_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
            stmt.setInt(1, session.getId());
            stmt.executeUpdate();
        }
        
        // Now insert all items
        String insertQuery = "INSERT INTO session_item (session_id, exercise_id, reps, weight, duration) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
            for (WorkoutItem item : session.getWorkoutItems()) {
                stmt.setInt(1, session.getId());
                stmt.setInt(2, item.getExercise().getID());
                stmt.setInt(3, item.getReps());
                
                // Set weight if exercise has weight
                if (item.getExercise().hasWeight()) {
                    stmt.setDouble(4, item.getWeight());
                } else {
                    stmt.setNull(4, Types.DOUBLE);
                }
                
                // Set duration if exercise is time-based
                if (item.getExercise().isTimeBased()) {
                    stmt.setDouble(5, item.getTime());
                } else {
                    stmt.setNull(5, Types.INTEGER);
                }
                
                stmt.addBatch();
            }
            
            stmt.executeBatch();
        }
    }
}
