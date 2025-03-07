package comp3350.gymbuddy.tests.utils;

import org.junit.After;
import org.junit.Before;

import comp3350.gymbuddy.persistence.PersistenceManager;

/**
 * Base class for all integration tests that handles proper test setup and cleanup.
 */
public abstract class IntegrationTestBase {
    
    @Before
    public void setUp() throws Exception {
        // Initialize test database if not already initialized
        TestUtils.initializeTestDatabase();
        
        // Reset PersistenceManager state to ensure clean test
        resetPersistenceManager();
        
        // Initialize specific test components
        setUpTestSpecifics();
    }
    
    /**
     * Override this method to set up test-specific components
     */
    protected abstract void setUpTestSpecifics();
    
    @After
    public void tearDown() {
        // Reset PersistenceManager fields to ensure clean state between tests
        resetPersistenceManager();
    }
    
    /**
     * Reset PersistenceManager static fields using reflection
     */
    private void resetPersistenceManager() {
        try {
            // Reset DAO instances
            java.lang.reflect.Field[] fields = PersistenceManager.class.getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                if (field.getType().isInterface()) {
                    field.setAccessible(true);
                    field.set(null, null);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to reset PersistenceManager: " + e.getMessage());
        }
    }
}