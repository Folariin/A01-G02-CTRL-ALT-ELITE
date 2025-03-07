package comp3350.gymbuddy.tests.logic;

import org.junit.Test;

import static org.junit.Assert.*;

import java.util.List;

import comp3350.gymbuddy.logic.managers.ExerciseManager;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.persistence.interfaces.IExerciseDB;
import comp3350.gymbuddy.persistence.PersistenceManager;
import comp3350.gymbuddy.tests.utils.IntegrationTestBase;

public class ExerciseManagerIntegrationTest extends IntegrationTestBase {
    
    private ExerciseManager exerciseManager;
    private IExerciseDB exerciseDB;

    @Override
    protected void setUpTestSpecifics() {
        // Use production database instance
        this.exerciseManager = new ExerciseManager(true);
        this.exerciseDB = PersistenceManager.getExerciseDB(true);
    }

    @Test
    public void testGetAll() {
        // Execute
        List<Exercise> result = exerciseManager.getAll();
        
        // Verify
        assertNotNull("Exercise list should not be null", result);
        assertEquals("Should find 2 exercises", 2, result.size());
        
        // Verify first exercise
        Exercise firstExercise = result.get(0);
        assertEquals("Exercise ID should be 1", 1, firstExercise.getID());
        assertEquals("Exercise name should match", "Push-Up", firstExercise.getName());
        assertFalse("Should not be time-based", firstExercise.isTimeBased());
        assertFalse("Should not have weight", firstExercise.hasWeight());
    }

    @Test
    public void testGetExerciseByID() {
        // Execute
        Exercise result = exerciseManager.getExerciseByID(1);
        
        // Verify
        assertNotNull("Exercise should not be null", result);
        assertEquals("Exercise ID should be 1", 1, result.getID());
        assertEquals("Exercise name should match", "Push-Up", result.getName());
    }
    
    @Test
    public void testGetNonExistentExercise() {
        // Execute - try to get an exercise that doesn't exist
        Exercise result = exerciseManager.getExerciseByID(999);
        
        // Verify
        assertNull("Exercise should be null for non-existent ID", result);
    }

    @Test
    public void testSearch() {
        // Execute - search for push-ups
        List<Exercise> results = exerciseManager.search("Push");
        
        // Verify
        assertNotNull("Search results should not be null", results);
        assertEquals("Should find 1 exercise", 1, results.size());
        assertEquals("Exercise name should contain search term", "Push-Up", results.get(0).getName());
        
        // Execute - search with no matches
        List<Exercise> noResults = exerciseManager.search("NonExistent");
        
        // Verify
        assertNotNull("Search results should not be null even when empty", noResults);
        assertTrue("Should find no exercises", noResults.isEmpty());
    }
    
    @Test
    public void testNullSearch() {
        // Execute - null search should return empty list, not throw exception
        List<Exercise> results = exerciseManager.search(null);
        
        // Verify
        assertNotNull("Results should not be null for null search", results);
        assertTrue("Results should be empty for null search", results.isEmpty());
    }
}

