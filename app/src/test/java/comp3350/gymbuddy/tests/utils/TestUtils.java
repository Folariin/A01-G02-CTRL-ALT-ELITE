package comp3350.gymbuddy.tests.utils;

import android.content.Context;

import org.mockito.Mockito;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.Tag;
import comp3350.gymbuddy.objects.WorkoutItem;
import comp3350.gymbuddy.persistence.hsqldb.HSQLDBHelper;

public class TestUtils {
    private static boolean initialized = false;
    
    /**
     * Initialize the database for tests with an in-memory HSQLDB
     */
    public static void initializeTestDatabase() throws Exception {
        if (!initialized) {
            // Create a mock Context for Android components
            Context mockContext = Mockito.mock(Context.class);
            Context mockAppContext = Mockito.mock(Context.class);
            File mockFile = Mockito.mock(File.class);
            
            // Setup mocks
            Mockito.when(mockContext.getApplicationContext()).thenReturn(mockAppContext);
            Mockito.when(mockAppContext.getFilesDir()).thenReturn(mockFile);
            Mockito.when(mockFile.getAbsolutePath()).thenReturn("./test_db");
            
            // Mock asset manager to return config properties
            String mockConfig = 
                "db.connection_string=jdbc:hsqldb:mem:testdb;shutdown=true\n" +
                "db.username=SA\n" +
                "db.password=";
            InputStream configStream = new ByteArrayInputStream(mockConfig.getBytes());
            
            // Setup mock asset manager
            android.content.res.AssetManager mockAssetManager = Mockito.mock(android.content.res.AssetManager.class);
            Mockito.when(mockAppContext.getAssets()).thenReturn(mockAssetManager);
            Mockito.when(mockAssetManager.open("config.properties")).thenReturn(configStream);
            
            // Load the actual Project.script content
            InputStream scriptStream = loadProjectScript();
            Mockito.when(mockAssetManager.open("db/Project.script")).thenReturn(scriptStream);
            
            // Initialize singleton with our mock context
            HSQLDBHelper.getInstance(mockContext).connect();
            initialized = true;
        }
    }
    
    /**
     * Load the actual Project.script file from the project resources
     */
    private static InputStream loadProjectScript() throws IOException {
        // Try to load from main source assets folder
        File scriptFile = new File("src/main/assets/db/Project.script");
        if (!scriptFile.exists()) {
            // Try another common location
            scriptFile = new File("app/src/main/assets/db/Project.script");
        }
        
        if (scriptFile.exists()) {
            return new FileInputStream(scriptFile);
        } else {
            // Fallback to the project path you provided
            String filePath = "c:/Users/ramat/StudioProjects/a01-g02-ctrl-alt-elite/app/src/main/assets/db/Project.script";
            File file = new File(filePath);
            if (file.exists()) {
                return new FileInputStream(file);
            }
        }
        
        // If we can't find the file, use the embedded script content instead
        System.out.println("WARNING: Project.script not found, using embedded script");
        String script = loadEmbeddedProjectScript();
        return new ByteArrayInputStream(script.getBytes());
    }
    
    /**
     * This is a backup in case the file loading fails
     */
    private static String loadEmbeddedProjectScript() {
        // Return the first part of the project script to ensure tests work
        return "CREATE TABLE IF NOT EXISTS PUBLIC.exercise (\n" +
               "    exercise_id INTEGER NOT NULL PRIMARY KEY,\n" +
               "    name VARCHAR(255) NOT NULL,\n" +
               "    instructions VARCHAR(500) NOT NULL,\n" +
               "    image_path VARCHAR(255),\n" +
               "    is_time_based BOOLEAN NOT NULL,\n" +
               "    has_weight BOOLEAN NOT NULL\n" +
               ");\n" +
               
               // Add a few essential INSERT statements for tests
               "INSERT INTO PUBLIC.exercise VALUES (\n" +
               "  1,\n" +
               "  'Push-Up',\n" +
               "  'Start in a plank position. Lower your body until your chest nearly touches the floor. Push back up.',\n" +
               "  'images/push_up.png',\n" +
               "  FALSE,\n" +
               "  FALSE\n" +
               ");\n" +
               
               "INSERT INTO PUBLIC.exercise VALUES (\n" +
               "  2,\n" +
               "  'Squat',\n" +
               "  'Stand with feet shoulder-width apart. Lower your body by bending your knees. Push back up.',\n" +
               "  'images/squat.png',\n" +
               "  FALSE,\n" +
               "  TRUE\n" +
               ");\n" +
               
               // Add minimal workout profile and session for tests
               "CREATE TABLE IF NOT EXISTS PUBLIC.workout_profile (\n" +
               "    profile_id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,\n" +
               "    profile_name VARCHAR(255) NOT NULL,\n" +
               "    icon_path VARCHAR(255) DEFAULT NULL\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS PUBLIC.workout_session (\n" +
               "    session_id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,\n" +
               "    start_time BIGINT NOT NULL,\n" +
               "    end_time BIGINT NOT NULL,\n" +
               "    profile_id INTEGER\n" +
               ");\n" +
               
               "INSERT INTO PUBLIC.workout_profile (profile_id, profile_name, icon_path) VALUES\n" +
               "(1, 'Test Profile', 'path/to/icon');\n" +
               
               "INSERT INTO PUBLIC.workout_session (session_id, start_time, end_time, profile_id) VALUES\n" +
               "(1, 1709823030000, 1709826630000, 1);";
    }
    
    /**
     * Reset the test database
     */
    public static void resetTestDatabase() {
        HSQLDBHelper.resetInstance();
        initialized = false;
    }
    
    /**
     * Helper method to print database contents for debugging
     */
    public static void printDatabaseContents(String tableName) {
        try {
            java.sql.Connection conn = comp3350.gymbuddy.persistence.hsqldb.HSQLDBHelper.getConnection();
            java.sql.Statement stmt = conn.createStatement();
            java.sql.ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName);
            
            java.sql.ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            System.out.println("\n=== Contents of " + tableName + " ===");
            // Print column headers
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println();
            
            // Print data
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
            System.out.println("================================\n");
            
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.err.println("Failed to print database contents: " + e.getMessage());
        }
    }
    
    /**
     * Creates a test exercise with default tags
     */
    public static Exercise createTestExercise(int id, String name, String instructions, String imagePath, boolean isTimeBased, boolean hasWeight) {
        List<Tag> tags = new ArrayList<>();
        tags.add(new Tag(Tag.TagType.EXERCISE_TYPE, "Default", "#000000", "#FFFFFF"));
        return new Exercise(id, name, tags, instructions, imagePath, isTimeBased, hasWeight);
    }

    /**
     * Creates a test exercise with specific tags
     */
    public static Exercise createTestExerciseWithTags(int id, String name, List<Tag> tags, String instructions, String imagePath, boolean isTimeBased, boolean hasWeight) {
        return new Exercise(id, name, tags, instructions, imagePath, isTimeBased, hasWeight);
    }

    /**
     * Creates an appropriate WorkoutItem based on the exercise type
     */
    public static WorkoutItem createWorkoutItem(Exercise exercise, int sets) {
        if (exercise.isTimeBased()) {
            return new WorkoutItem(exercise, sets, 60.0); // 60 seconds per set
        } else if (exercise.hasWeight()) {
            return new WorkoutItem(exercise, sets, 10, 135.0); // 10 reps, 135 lbs
        } else {
            return new WorkoutItem(exercise, sets, 10, 0.0); // 10 reps, no weight
        }
    }
}
