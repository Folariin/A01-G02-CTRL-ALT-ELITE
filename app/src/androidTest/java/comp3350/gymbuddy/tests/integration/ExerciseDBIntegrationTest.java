package comp3350.gymbuddy.tests.integration;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.persistence.exception.DBException;
import comp3350.gymbuddy.persistence.hsqldb.ExerciseHSQLDB;
import comp3350.gymbuddy.persistence.interfaces.IExerciseDB;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ExerciseDBIntegrationTest extends DBIntegrationTestHelper {
    
    @Test
    public void testGetAllExercises() {
        IExerciseDB exerciseDB = new ExerciseHSQLDB();
        
        try {
            List<Exercise> exercises = exerciseDB.getAll();
            assertNotNull("Exercise list should not be null", exercises);
            assertFalse("Exercise list should not be empty (initial data)", exercises.isEmpty());
            
            // Verify expected initial exercise exists - assuming "Push-Up" is in insert_data.sql
            boolean foundPushUp = false;
            for (Exercise exercise : exercises) {
                if ("Push-Up".equals(exercise.getName())) {
                    foundPushUp = true;
                    break;
                }
            }
            assertTrue("Should find Push-Up exercise in database", foundPushUp);
            
        } catch (DBException e) {
            fail("Database exception: " + e.getMessage());
        }
    }
    
    @Test
    public void testGetExerciseByID() {
        IExerciseDB exerciseDB = new ExerciseHSQLDB();
        
        try {
            // Assuming exercise with ID 1 exists from initial data
            Exercise exercise = exerciseDB.getExerciseByID(1);
            assertNotNull("Exercise with ID 1 should exist", exercise);
            assertEquals("Exercise ID should match", 1, exercise.getID());
            
            // Test non-existent ID
            Exercise nonExistent = exerciseDB.getExerciseByID(999);
            assertNull("Exercise with ID 999 should not exist", nonExistent);
            
        } catch (DBException e) {
            fail("Database exception: " + e.getMessage());
        }
    }

    @Test
    public void testInsertCustomExercise() {
        IExerciseDB exerciseDB = new ExerciseHSQLDB();

        try {
            Exercise newExercise = new Exercise(0, "Test Exercise", null, "Test instructions", null, false, false);
            newExercise.setCustom(true); // Mark as custom

            exerciseDB.insertExercise(newExercise);

            // Check if it exists in the DB
            List<Exercise> exercises = exerciseDB.getAll();
            boolean found = exercises.stream().anyMatch(e -> "Test Exercise".equals(e.getName()) && e.isCustom());

            assertTrue("Custom exercise should be inserted", found);

        } catch (DBException e) {
            fail("Database exception: " + e.getMessage());
        }
    }

    @Test
    public void testDeleteCustomExercise() {
        IExerciseDB exerciseDB = new ExerciseHSQLDB();

        try {
            // Insert a test exercise first
            Exercise newExercise = new Exercise(0, "To Be Deleted", null, "Delete me", null, false, false);
            newExercise.setCustom(true);
            exerciseDB.insertExercise(newExercise);

            // Get the inserted exercise from DB
            List<Exercise> exercises = exerciseDB.getAll();
            Exercise toDelete = exercises.stream().filter(e -> "To Be Deleted".equals(e.getName())).findFirst().orElse(null);

            assertNotNull("Custom exercise to delete should exist", toDelete);

            // Attempt to delete
            exerciseDB.deleteExercise(toDelete);

            // Verify deletion
            exercises = exerciseDB.getAll();
            boolean exists = exercises.stream().anyMatch(e -> "To Be Deleted".equals(e.getName()));

            assertFalse("Exercise should be deleted", exists);

        } catch (DBException e) {
            fail("Database exception: " + e.getMessage());
        }
    }

    @Test
    public void testCannotDeleteDefaultExercise() {
        IExerciseDB exerciseDB = new ExerciseHSQLDB();

        try {
            // Get a default exercise (first in DB)
            List<Exercise> exercises = exerciseDB.getAll();
            Exercise defaultExercise = exercises.stream().filter(e -> !e.isCustom()).findFirst().orElse(null);

            assertNotNull("There should be at least one default exercise", defaultExercise);

            // Try to delete it
            try {
                exerciseDB.deleteExercise(defaultExercise);
                fail("Should not be able to delete a default exercise!");
            } catch (DBException e) {
                // Expected exception, meaning test passes
            }

        } catch (DBException e) {
            fail("Database exception: " + e.getMessage());
        }
    }
}