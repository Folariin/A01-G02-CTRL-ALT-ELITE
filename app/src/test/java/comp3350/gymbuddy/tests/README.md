# GymBuddy Integration Tests

This folder contains integration tests for the GymBuddy application.

## Running the Tests

### Running the Entire Suite

To run all integration tests:

1. Right-click on `IntegrationTestSuite.java`
2. Select "Run 'IntegrationTestSuite'" 

### Running Individual Tests

To run a specific integration test:

1. Right-click on the test class (e.g., `ExerciseManagerIntegrationTest.java`)
2. Select "Run 'ExerciseManagerIntegrationTest'"

## Adding New Integration Tests

To add a new integration test:

1. Create a new test class that extends `IntegrationTestBase`
2. Implement the `setUpTestSpecifics()` method
3. Add your test class to the `@Suite.SuiteClasses` array in `IntegrationTestSuite.java`

Example:

```java
public class MyNewIntegrationTest extends IntegrationTestBase {
    private MyManager myManager;
    
    @Override
    protected void setUpTestSpecifics() {
        // Initialize your test components
        myManager = new MyManager(true); // true = use HSQLDB implementation
    }
    
    @Test
    public void testSomething() {
        // Your test code
        assertNotNull(myManager.getSomething());
    }
}
```

## Troubleshooting

If you encounter database errors:

1. Check that Mockito is correctly included in your build.gradle file
2. Ensure the Project.script file path is correct in TestUtils.java 
3. Use TestUtils.printDatabaseContents("TABLE_NAME") to debug data issues