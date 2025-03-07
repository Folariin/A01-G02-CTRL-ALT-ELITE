package comp3350.gymbuddy.tests.utils;

import android.content.Context;
import android.content.res.AssetManager;

import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;

import comp3350.gymbuddy.GlobalApplication;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.Tag;
import comp3350.gymbuddy.objects.WorkoutItem;
import comp3350.gymbuddy.persistence.hsqldb.HSQLDBHelper;

public class TestUtils {
    private static final String TEST_DB_PATH = "testdb";
    private static boolean initialized = false;
    private static Context mockContext = null;
    
    /**
     * Initialize the test database
     */
    public static void initializeTestDatabase() {
        try {
            if (!initialized) {
                // First set up mock context
                setupMockContext();
                
                // Reset HSQLDBHelper state
                resetHSQLDBHelper();
                
                // Set GlobalApplication context to our mock
                setGlobalApplicationContext(mockContext);
                
                System.out.println("Test database initialized successfully");
                initialized = true;
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize test database: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Test database initialization failed", e);
        }
    }
    
    /**
     * Reset the test database - call after tests are complete
     */
    public static void resetTestDatabase() {
        try {
            // Reset HSQLDBHelper state to clean up for next test run
            resetHSQLDBHelper();
            initialized = false;
            System.out.println("Test database reset successfully");
        } catch (Exception e) {
            System.err.println("Failed to reset test database: " + e.getMessage());
        }
    }
    
    /**
     * Set up a mock context for testing
     */
    private static void setupMockContext() throws IOException {
        // Create mock objects
        mockContext = Mockito.mock(Context.class);
        Context mockAppContext = Mockito.mock(Context.class);
        File mockFilesDir = Mockito.mock(File.class);
        File mockDbFile = Mockito.mock(File.class);
        AssetManager mockAssetManager = Mockito.mock(AssetManager.class);
        
        // Configure the mocks - important for HSQLDBHelper
        Mockito.when(mockContext.getApplicationContext()).thenReturn(mockAppContext);
        Mockito.when(mockAppContext.getFilesDir()).thenReturn(mockFilesDir);
        Mockito.when(mockFilesDir.getAbsolutePath()).thenReturn("/mock/files/dir");
        Mockito.when(new File(mockFilesDir, "gymbuddydb")).thenReturn(mockDbFile);
        Mockito.when(mockDbFile.getAbsolutePath()).thenReturn("/mock/files/dir/gymbuddydb");
        
        // Mock the asset manager
        Mockito.when(mockContext.getAssets()).thenReturn(mockAssetManager);
        Mockito.when(mockAppContext.getAssets()).thenReturn(mockAssetManager);
        
        // Set up the SQL script files
        String createTablesScript = getCreateTablesScript();
        String insertDataScript = getInsertDataScript();
        
        Mockito.when(mockAssetManager.open("create_tables.sql"))
            .thenReturn(new ByteArrayInputStream(createTablesScript.getBytes()));
        
        Mockito.when(mockAssetManager.open("insert_data.sql"))
            .thenReturn(new ByteArrayInputStream(insertDataScript.getBytes()));
    }
    
    /**
     * Reset HSQLDBHelper using reflection
     */
    private static void resetHSQLDBHelper() {
        try {
            // Use reflection to reset HSQLDBHelper state - access private static fields
            java.lang.reflect.Field instanceField = HSQLDBHelper.class.getDeclaredField("instance");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
            
            java.lang.reflect.Field initializedField = HSQLDBHelper.class.getDeclaredField("initialized");
            initializedField.setAccessible(true);
            initializedField.set(null, false);
        } catch (Exception e) {
            System.err.println("Failed to reset HSQLDBHelper: " + e.getMessage());
        }
    }
    
    /**
     * Set the GlobalApplication context using reflection
     */
    private static void setGlobalApplicationContext(Context context) {
        try {
            java.lang.reflect.Field appContextField = GlobalApplication.class.getDeclaredField("appContext");
            appContextField.setAccessible(true);
            appContextField.set(null, context.getApplicationContext());
        } catch (Exception e) {
            System.err.println("Failed to set GlobalApplication context: " + e.getMessage());
        }
    }
    
    /**
     * Get the mock context
     */
    public static Context getMockContext() {
        if (mockContext == null) {
            try {
                setupMockContext();
            } catch (Exception e) {
                System.err.println("Failed to set up mock context: " + e.getMessage());
            }
        }
        return mockContext;
    }
    
    /**
     * Get the create tables script
     */
    private static String getCreateTablesScript() {
        return "CREATE TABLE IF NOT EXISTS exercise (\n" +
               "    exercise_id INTEGER NOT NULL PRIMARY KEY,\n" +
               "    name VARCHAR(255) NOT NULL,\n" +
               "    instructions VARCHAR(500) NOT NULL,\n" +
               "    image_path VARCHAR(255),\n" +
               "    is_time_based BOOLEAN NOT NULL,\n" +
               "    has_weight BOOLEAN NOT NULL\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS tag (\n" +
               "    tag_id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,\n" +
               "    tag_type VARCHAR(30) NOT NULL,\n" +
               "    tag_name VARCHAR(50) NOT NULL,\n" +
               "    text_color VARCHAR(7) NOT NULL,\n" +
               "    bg_color VARCHAR(7) NOT NULL\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS exercise_tag (\n" +
               "    exercise_id INTEGER NOT NULL,\n" +
               "    tag_id INTEGER NOT NULL,\n" +
               "    PRIMARY KEY (exercise_id, tag_id),\n" +
               "    FOREIGN KEY (exercise_id) REFERENCES exercise(exercise_id),\n" +
               "    FOREIGN KEY (tag_id) REFERENCES tag(tag_id)\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS workout_profile (\n" +
               "    profile_id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,\n" +
               "    profile_name VARCHAR(255) NOT NULL,\n" +
               "    icon_path VARCHAR(255) DEFAULT NULL\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS workout_item (\n" +
               "    item_id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,\n" +
               "    profile_id INTEGER NOT NULL,\n" +
               "    exercise_id INTEGER NOT NULL,\n" +
               "    sets INTEGER NOT NULL,\n" +
               "    reps INTEGER,\n" +
               "    weight DOUBLE,\n" +
               "    duration DOUBLE,\n" +
               "    FOREIGN KEY (profile_id) REFERENCES workout_profile(profile_id),\n" +
               "    FOREIGN KEY (exercise_id) REFERENCES exercise(exercise_id)\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS workout_session (\n" +
               "    session_id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,\n" +
               "    start_time BIGINT NOT NULL,\n" +
               "    end_time BIGINT NOT NULL,\n" +
               "    profile_id INTEGER,\n" +
               "    FOREIGN KEY (profile_id) REFERENCES workout_profile(profile_id)\n" +
               ");\n" +
               
               "CREATE TABLE IF NOT EXISTS session_item (\n" +
               "    session_id INTEGER NOT NULL,\n" +
               "    exercise_id INTEGER NOT NULL,\n" +
               "    reps INTEGER,\n" +
               "    weight DOUBLE,\n" +
               "    duration DOUBLE,\n" +
               "    PRIMARY KEY (session_id, exercise_id),\n" +
               "    FOREIGN KEY (session_id) REFERENCES workout_session(session_id),\n" +
               "    FOREIGN KEY (exercise_id) REFERENCES exercise(exercise_id)\n" +
               ");";
    }
    
    /**
     * Get the insert data script
     */
    private static String getInsertDataScript() {
        return "INSERT INTO tag (tag_id, tag_type, tag_name, text_color, bg_color) VALUES " +
               "(1, 'EXERCISE_TYPE', 'Strength', '#FFFFFF', '#FF0000'), " +
               "(2, 'EXERCISE_TYPE', 'Cardio', '#FFFFFF', '#0000FF'), " +
               "(3, 'MUSCLE_GROUP', 'Chest', '#000000', '#FFFF00'), " +
               "(4, 'MUSCLE_GROUP', 'Legs', '#000000', '#00FF00');\n" +
               
               "INSERT INTO exercise VALUES " +
               "(1, 'Push-Up', 'Start in a plank position. Lower your body until your chest nearly touches the floor. Push back up.', " +
               "'images/push_up.png', FALSE, FALSE), " +
               "(2, 'Squat', 'Stand with feet shoulder-width apart. Lower your body by bending your knees. Push back up.', " +
               "'images/squat.png', FALSE, TRUE), " +
               "(3, 'Plank', 'Start in a push-up position but with your weight on your forearms. Hold this position.', " +
               "'images/plank.png', TRUE, FALSE);\n" +
               
               "INSERT INTO exercise_tag VALUES " +
               "(1, 1), (1, 3), (2, 1), (2, 4), (3, 1);\n" +
               
               "INSERT INTO workout_profile (profile_id, profile_name, icon_path) VALUES " +
               "(1, 'Test Profile', 'path/to/icon');\n" +
               
               "INSERT INTO workout_item (profile_id, exercise_id, sets, reps, weight, duration) VALUES " +
               "(1, 1, 3, 10, NULL, NULL), " +
               "(1, 2, 3, 10, 135.0, NULL), " +
               "(1, 3, 3, NULL, NULL, 60.0);\n" +
               
               "INSERT INTO workout_session (session_id, start_time, end_time, profile_id) VALUES " +
               "(1, 1709823030000, 1709826630000, 1);\n" +
               
               "INSERT INTO session_item VALUES " +
               "(1, 1, 10, NULL, NULL), " +
               "(1, 2, 8, 135.0, NULL), " +
               "(1, 3, NULL, NULL, 45.0);";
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
