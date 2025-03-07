package comp3350.gymbuddy.tests.logic;

import org.junit.Test;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import comp3350.gymbuddy.logic.managers.WorkoutManager;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.WorkoutItem;
import comp3350.gymbuddy.objects.WorkoutProfile;
import comp3350.gymbuddy.persistence.PersistenceManager;
import comp3350.gymbuddy.persistence.interfaces.IWorkoutDB;
import comp3350.gymbuddy.tests.utils.IntegrationTestBase;
import comp3350.gymbuddy.tests.utils.TestUtils;

public class WorkoutManagerIntegrationTest extends IntegrationTestBase {
    
    private WorkoutManager workoutManager;
    private IWorkoutDB workoutDB;

    @Override
    protected void setUpTestSpecifics() {
        // Use production database instance
        this.workoutManager = new WorkoutManager(true);
        this.workoutDB = PersistenceManager.getWorkoutDB(true);
    }

    @Test
    public void testGetAll() {
        // Execute
        List<WorkoutProfile> result = workoutManager.getAll();
        
        // Verify
        assertNotNull("Workout list should not be null", result);
        assertEquals("Should find 1 workout profile", 1, result.size());
        
        // Verify workout profile
        WorkoutProfile profile = result.get(0);
        assertEquals("Profile ID should be 1", 1, profile.getId());
        assertEquals("Profile name should match", "Test Profile", profile.getName());
        assertEquals("Icon path should match", "path/to/icon", profile.getIconPath());
    }

    @Test
    public void testSaveWorkout() {
        // Create a workout profile to save
        WorkoutProfile newProfile = new WorkoutProfile("New Test Profile", "path/to/new/icon");
        List<WorkoutItem> workoutItems = new ArrayList<>();
        
        // Add a workout item using the helper methods
        Exercise exercise = TestUtils.createTestExercise(1, "Push-Up", "Basic push-up", "path/to/image", false, false);
        workoutItems.add(TestUtils.createWorkoutItem(exercise, 3)); // 3 sets
        
        // Set the workout items to the profile
        newProfile.setWorkoutItems(workoutItems);
        
        // Execute
        workoutManager.saveWorkout(newProfile);
        
        // Verify by getting all profiles
        List<WorkoutProfile> allProfiles = workoutManager.getAll();
        assertNotNull("Profile list should not be null", allProfiles);
        assertEquals("Should now have 2 profiles", 2, allProfiles.size());
        
        // Find our newly added profile by name
        WorkoutProfile savedProfile = null;
        for (WorkoutProfile profile : allProfiles) {
            if ("New Test Profile".equals(profile.getName())) {
                savedProfile = profile;
                break;
            }
        }
        
        assertNotNull("New profile should be found", savedProfile);
        assertEquals("Profile name should match", "New Test Profile", savedProfile.getName());
        assertEquals("Icon path should match", "path/to/new/icon", savedProfile.getIconPath());
        
        // Verify the workout items were saved correctly
        List<WorkoutItem> savedItems = savedProfile.getWorkoutItems();
        assertNotNull("Workout items should not be null", savedItems);
        assertFalse("Workout items should not be empty", savedItems.isEmpty());
        
        // Check first workout item
        WorkoutItem firstItem = savedItems.get(0);
        assertEquals("Exercise ID should match", 1, firstItem.getExercise().getID());
        assertEquals("Sets should match", 3, firstItem.getSets());
    }
    
    @Test
    public void testInvalidSaveWorkout() {
        // Create an invalid workout profile (null name)
        WorkoutProfile invalidProfile = new WorkoutProfile(null, "path/to/icon");
        
        // Execute and verify exception is thrown
        try {
            workoutManager.saveWorkout(invalidProfile);
            fail("Should have thrown exception for null name");
        } catch (Exception e) {
            assertTrue("Exception should indicate invalid data", 
                e.getMessage().contains("invalid") || e.getMessage().contains("null"));
        }
    }
}
