package comp3350.gymbuddy.logic.managers;

import java.util.ArrayList;
import java.util.List;

import comp3350.gymbuddy.objects.WorkoutSession;
import comp3350.gymbuddy.persistence.PersistenceManager;
import comp3350.gymbuddy.persistence.exception.DBException;
import comp3350.gymbuddy.persistence.interfaces.IWorkoutSessionDB;

public class WorkoutSessionManager {

    private final IWorkoutSessionDB workoutSessionDB;

    public WorkoutSessionManager(boolean forProduction) {
        this.workoutSessionDB = PersistenceManager.getWorkoutSessionDB(forProduction);
    }

    public WorkoutSession getWorkoutSessionByID(int id) {
        try {
            return workoutSessionDB.getWorkoutSessionByid(id);
        } catch (DBException e) {
            System.err.println("Error retrieving workout session by ID: " + e.getMessage());
            return null;
        }
    }

    public List<WorkoutSession> getAll() {
        try {
            return workoutSessionDB.getAll();
        } catch (DBException e) {
            System.err.println("Error retrieving all workout sessions: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<WorkoutSession> search(String searchString) {
        try {
            // Handle null search strings by returning empty list
            if (searchString == null) {
                return new ArrayList<>();
            }
            
            return workoutSessionDB.search(searchString);
        } catch (DBException e) {
            System.err.println("Error searching workout sessions: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void saveWorkoutSession(WorkoutSession session) {
        try {
            if (session == null) {
                throw new IllegalArgumentException("Workout session cannot be null");
            }
            
            workoutSessionDB.saveWorkoutSession(session);
        } catch (DBException e) {
            System.err.println("Error saving workout session: " + e.getMessage());
        }
    }
}
