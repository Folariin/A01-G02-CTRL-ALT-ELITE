package comp3350.gymbuddy.tests.logic;

import org.junit.Test;

import static org.junit.Assert.*;

import java.util.List;

import comp3350.gymbuddy.logic.managers.WorkoutSessionManager;
import comp3350.gymbuddy.objects.WorkoutSession;
import comp3350.gymbuddy.persistence.PersistenceManager;
import comp3350.gymbuddy.persistence.interfaces.IWorkoutSessionDB;
import comp3350.gymbuddy.tests.utils.IntegrationTestBase;

public class WorkoutSessionManagerIntegrationTest extends IntegrationTestBase {
    
    private WorkoutSessionManager workoutSessionManager;
    private IWorkoutSessionDB workoutSessionDB;

    @Override
    protected void setUpTestSpecifics() {
        // Use production database instance
        this.workoutSessionManager = new WorkoutSessionManager(true);
        this.workoutSessionDB = PersistenceManager.getWorkoutSessionDB(true);
    }

    @Test
    public void testGetAll() {
        // Execute
        List<WorkoutSession> result = workoutSessionManager.getAll();
        
        // Verify
        assertNotNull("Session list should not be null", result);
        assertEquals("Should find 1 workout session", 1, result.size());
        
        // Verify workout session
        WorkoutSession session = result.get(0);
        assertEquals("Session ID should be 1", 1, session.getId());
        assertEquals("Start time should match", 1709823030000L, session.getStartTime());
        assertEquals("End time should match", 1709826630000L, session.getEndTime());
    }

    @Test
    public void testGetWorkoutSessionByID() {
        // Execute
        WorkoutSession result = workoutSessionManager.getWorkoutSessionByID(1);
        
        // Verify
        assertNotNull("Session should not be null", result);
        assertEquals("Session ID should be 1", 1, result.getId());
        assertEquals("Start time should match", 1709823030000L, result.getStartTime());
    }
    
    @Test
    public void testInvalidGetWorkoutSessionByID() {
        // Execute - try to get a session that doesn't exist
        WorkoutSession result = workoutSessionManager.getWorkoutSessionByID(999);
        
        // Verify
        assertNull("Session should be null for non-existent ID", result);
    }

    @Test
    public void testSearch() {
        // Execute - search by date (implementation depends on how dates are stored)
        List<WorkoutSession> results = workoutSessionManager.search("2025-03-07");
        
        // Verify
        assertNotNull("Search results should not be null", results);
        // Further assertions depend on how search is implemented
    }
    
    @Test
    public void testInvalidSearch() {
        // Execute - search with term that won't match
        List<WorkoutSession> results = workoutSessionManager.search("NonExistent");
        
        // Verify
        assertNotNull("Results should not be null for invalid search", results);
        assertTrue("Results should be empty for invalid search", results.isEmpty());
    }
    
    @Test
    public void testNullSearch() {
        // Execute - null search should return empty list, not throw exception
        List<WorkoutSession> results = workoutSessionManager.search(null);
        
        // Verify
        assertNotNull("Results should not be null for null search", results);
        assertTrue("Results should be empty for null search", results.isEmpty());
    }
}
