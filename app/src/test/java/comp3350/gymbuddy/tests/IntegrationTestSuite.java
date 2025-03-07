package comp3350.gymbuddy.tests;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import comp3350.gymbuddy.tests.logic.ExerciseManagerIntegrationTest;
import comp3350.gymbuddy.tests.logic.WorkoutManagerIntegrationTest;
import comp3350.gymbuddy.tests.logic.WorkoutSessionManagerIntegrationTest;
import comp3350.gymbuddy.tests.utils.TestUtils;

/**
 * Test suite that runs all integration tests.
 * This ensures proper database setup once for all tests.
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    // Add all integration test classes here
    ExerciseManagerIntegrationTest.class,
    WorkoutManagerIntegrationTest.class,
    WorkoutSessionManagerIntegrationTest.class,
    // Add any new integration test classes here
})
public class IntegrationTestSuite {
    
    @BeforeClass
    public static void setUpSuite() {
        System.out.println("Starting Integration Test Suite");
        try {
            // Initialize test database once for all tests
            TestUtils.initializeTestDatabase();
        } catch (Exception e) {
            System.err.println("Failed to set up test database: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to set up test database", e);
        }
    }
    
    @AfterClass
    public static void tearDownSuite() {
        System.out.println("Completed Integration Test Suite");
        TestUtils.resetTestDatabase();
    }
}