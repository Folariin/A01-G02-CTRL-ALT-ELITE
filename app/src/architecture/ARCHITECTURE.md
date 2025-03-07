# GymBuddy Architecture Documentation

## Table of Contents
1. [Introduction](#introduction)
2. [Architecture Overview](#architecture-overview)
3. [Application Package](#application-package)
4. [Presentation Layer](#presentation-layer)
5. [Business Logic Layer](#business-logic-layer)
6. [Persistence Layer](#persistence-layer)
7. [Domain Objects](#domain-objects)
8. [Testing Architecture](#testing-architecture)
9. [Data Flow](#data-flow)
10. [Key Design Patterns](#key-design-patterns)

> **Note:** You can also view this architecture as a diagram in the [architecture.svg](architecture.svg) file.

## Introduction

GymBuddy is an Android application that helps users plan, track, and manage their workout routines. This document describes the architecture of the application, explaining each component and how they interact.

## Architecture Overview

GymBuddy follows a layered architecture pattern with clear separation of concerns:

```mermaid
graph TD
    ApplicationLayer --> PresentationLayer
    PresentationLayer --> LogicLayer
    LogicLayer --> PersistenceLayer
    PersistenceLayer --> DomainObjects
```

Each layer has specific responsibilities:
- **Application Layer**: Global configuration and initialization
- **Presentation Layer**: User interface components
- **Business Logic Layer**: Application business rules
- **Persistence Layer**: Data storage and retrieval
- **Domain Objects**: Core data models shared across layers

## Application Package

The Application package manages application-wide configuration and initialization.

### Components

- **GymBuddyApplication**: Android Application class that serves as the entry point
  - Initializes components before any activities start
  - Configures global state and services

- **GlobalConfig**: Singleton that manages application-wide settings
  - Stores the database file path
  - Provides configuration to other components
  - Example methods: `setDbPath()`, `getDbPath()`

### Initialization Flow

1. `GymBuddyApplication` is created when the app launches
2. Base configuration is initialized
3. `MainActivity` calls `GlobalConfig.setDbPath()` to configure database location
4. Other components access configuration via `GlobalConfig.getInstance()`

## Presentation Layer

The Presentation layer contains UI components that users interact with.

### Components

- **Activities**
  - `MainActivity`: The entry point activity
  - `WorkoutBuilderActivity`: Interface for creating/editing workout profiles
  - `WorkoutLogActivity`: Shows workout history and logs
  - `BaseActivity`: Common functionality shared by all activities

- **Fragments**
  - Dialog fragments for exercise selection, workout configuration
  - List fragments for displaying exercises and workout profiles

- **Adapters**
  - `ExerciseAdapter`: Binds exercise data to RecyclerView
  - `WorkoutProfileAdapter`: Displays workout profiles
  - `WorkoutSessionAdapter`: Shows workout history

- **Presentation Utilities**
  - UI helper classes
  - Custom views
  - Animation utilities

### Responsibilities

- Display data to users
- Capture user input
- Delegate business operations to Logic layer
- Handle UI state and transitions

## Business Logic Layer

The Logic layer contains the core application logic and business rules.

### Components

- **Managers**
  - `ExerciseManager`: Handles operations related to exercises
  - `WorkoutManager`: Manages workout profiles and routines
  - `WorkoutSessionManager`: Tracks workout sessions and history

- **Validators**
  - Input validation logic
  - Business rule enforcement

- **Logic Exceptions**
  - Custom exceptions for business rule violations

### Responsibilities

- Implement business rules
- Coordinate between UI and data access
- Validate user input
- Transform data between presentation and persistence formats

## Persistence Layer

The Persistence layer handles data storage and retrieval.

### Components

- **PersistenceManager**
  - Factory that creates appropriate database implementations
  - Switches between production and test implementations
  - Example methods: `getWorkoutDB()`, `getExerciseDB()`

- **Database Interfaces**
  - `IExerciseDB`: Contract for exercise data operations
  - `IWorkoutDB`: Contract for workout profile operations
  - `IWorkoutSessionDB`: Contract for workout session history

- **HSQLDB Implementations**
  - `HSQLDBHelper`: Manages database connections and initialization
  - `ExerciseHSQLDB`: Implements `IExerciseDB` using HSQLDB
  - `WorkoutHSQLDB`: Implements `IWorkoutDB` using HSQLDB
  - `WorkoutSessionHSQLDB`: Implements `IWorkoutSessionDB` using HSQLDB

- **Stub Implementations**
  - In-memory implementations for testing
  - `ExerciseStub`, `WorkoutStub`, `WorkoutSessionStub`

- **Persistence Exceptions**
  - `DBException`: Wraps database-specific errors

### Database Connection Flow

1. `HSQLDBHelper` calls `GlobalConfig.getDbPath()` to get database location
2. `HSQLDBHelper` initializes the connection based on this path
3. DAO classes (`ExerciseHSQLDB`, etc.) use `HSQLDBHelper.getConnection()`
4. `PersistenceManager` returns appropriate implementation based on `forProduction` flag

## Domain Objects

Domain objects represent the core data models used throughout the application.

### Key Classes

- **Exercise**: Represents a physical exercise
  - Properties: id, name, instructions, image path, tags, time-based flag, weight flag
  - Used by managers, database layers, and UI components

- **Tag**: Categorizes exercises
  - Properties: type, name, text color, background color

- **WorkoutProfile**: Represents a workout routine configuration
  - Properties: id, name, icon path, list of workout items
  - Contains methods to manage workout items

- **WorkoutItem**: A specific exercise configuration within a workout
  - Properties: exercise, sets, reps, weight, duration
  - Different constructors for time-based vs. rep-based exercises

- **WorkoutSession**: Records a completed workout
  - Properties: id, start time, end time, profile id, list of performed items

## Testing Architecture

The testing structure ensures code quality and proper functionality.

### Test Organization

- **Test Suites**
  - `AllTests`: Runs all unit tests
  - `IntegrationTestSuite`: Runs integration tests with database setup

- **Unit Tests**
  - Test individual components in isolation
  - Use stub implementations for external dependencies
  - Fast execution, no database required

- **Integration Tests**
  - Test interactions between components
  - Use in-memory database
  - All extend `IntegrationTestBase` for common setup

- **Test Utilities**
  - `TestUtils`: Helper methods for test setup/teardown
  - Mocks for Android components like Context
  - In-memory database initialization

### Integration Test Flow

1. `IntegrationTestSuite.setUpSuite()` calls `TestUtils.initializeTestDatabase()`
2. `TestUtils` creates mock Android Context and initializes database
3. Individual tests run against this database
4. `IntegrationTestSuite.tearDownSuite()` calls `TestUtils.resetTestDatabase()`

## Data Flow

### User Creates a Workout Profile

1. User interacts with `WorkoutBuilderActivity`
2. Activity collects data and calls `WorkoutManager.saveWorkout()`
3. `WorkoutManager` validates input and formats data
4. `WorkoutManager` calls `PersistenceManager.getWorkoutDB().saveWorkout()`
5. `WorkoutHSQLDB` saves data to database via `HSQLDBHelper`
6. UI is updated with success/failure message

### User Views Exercise List

1. `ExerciseListFragment` calls `ExerciseManager.getAll()`
2. `ExerciseManager` calls `PersistenceManager.getExerciseDB().getAll()`
3. `ExerciseHSQLDB` queries database and returns `List<Exercise>`
4. `ExerciseManager` applies any business logic to the results
5. `ExerciseAdapter` binds the data to RecyclerView

## Key Design Patterns

### Singleton Pattern
- Used for `GlobalConfig` and `HSQLDBHelper` to ensure one instance
- Manages shared resources like database connections

### Factory Pattern
- `PersistenceManager` acts as a factory creating database implementations
- Allows switching between production and test implementations

### Strategy Pattern
- Different database strategies (HSQLDB vs Stubs) can be used interchangeably
- Enables testing without actual database dependencies

### Repository Pattern
- DAO classes abstract data access details
- Provides clean interfaces for business logic to use

### Observer Pattern
- UI components observe changes in data
- LiveData or similar mechanism updates UI when data changes

### Template Method Pattern
- `IntegrationTestBase` defines common test setup
- Specific test classes implement test-specific behaviors

## Complete Architecture Diagram

```mermaid
graph TD
    %% APPLICATION PACKAGE
    subgraph application ["Application Package"]
        app_class[GymBuddyApplication]
        global_config[GlobalConfig]
    end
    
    %% PRESENTATION LAYER
    subgraph presentation ["Presentation Layer"]
        activities[Activities]
        fragments[Fragments]
        adapters[Adapters]
        util_p[Presentation Utilities]
    end
    
    %% LOGIC LAYER
    subgraph logic ["Business Logic Layer"]
        managers[Managers]
        validator[Input Validator]
        exceptions_l[Logic Exceptions]
    end
    
    %% PERSISTENCE LAYER
    subgraph persistence ["Persistence Layer"]
        interfaces[DB Interfaces]
        hsqldb[HSQLDB Implementations]
        stubs[Stub Implementations]
        exceptions_p[Persistence Exceptions]
        persistence_manager[Persistence Manager]
    end
    
    %% OBJECTS/DOMAIN LAYER
    subgraph domain ["Domain Objects"]
        exercise[Exercise]
        workout_profile[WorkoutProfile]
        workout_item[WorkoutItem]
        workout_session[WorkoutSession]
        tag[Tag]
    end
    
    %% TESTING LAYER
    subgraph testing ["Testing"]
        test_suites[Test Suites]
        integration_tests[Integration Tests]
        unit_tests[Unit Tests]
        test_utils[Test Utilities]
    end
    
    %% RELATIONSHIPS - APPLICATION LEVEL
    app_class -->|initializes| global_config
    app_class -->|initializes| persistence_manager
    global_config -->|provides db path to| hsqldb
    
    %% RELATIONSHIPS - ACTIVITY TO CONFIG
    act_main[MainActivity] -->|sets db path on| global_config
    
    %% OTHER RELATIONSHIPS
    activities -->|uses| adapters
    activities -->|uses| managers
    fragments -->|uses| adapters
    adapters -->|displays| domain
    
    managers -->|validates| validator
    managers -->|accesses| persistence_manager
    managers -->|manages| domain
    managers -->|throws| exceptions_l
    
    persistence_manager -->|creates| interfaces
    persistence_manager -->|creates| hsqldb
    persistence_manager -->|creates| stubs
    
    interfaces -.->|implemented by| hsqldb
    interfaces -.->|implemented by| stubs
    
    hsqldb -->|throws| exceptions_p
    stubs -->|throws| exceptions_p
    hsqldb -->|manipulates| domain
    stubs -->|manipulates| domain
    
    db_helper[HSQLDBHelper] -->|gets db path from| global_config
    
    unit_tests -->|tests| domain
    unit_tests -->|tests| managers
    integration_tests -->|tests| managers
    integration_tests -->|uses| test_utils
    test_suites -->|runs| unit_tests
    test_suites -->|runs| integration_tests
    
    %% SPECIFIC COMPONENTS
    activities -->|contains| act_main
    activities -->|contains| act_workout[WorkoutBuilderActivity]
    activities -->|contains| act_log[WorkoutLogActivity]
    activities -->|contains| act_base[BaseActivity]
    
    managers -->|contains| mgr_exercise[ExerciseManager]
    managers -->|contains| mgr_workout[WorkoutManager]
    managers -->|contains| mgr_session[WorkoutSessionManager]
    
    interfaces -->|contains| iface_exercise[IExerciseDB]
    interfaces -->|contains| iface_workout[IWorkoutDB]
    interfaces -->|contains| iface_session[IWorkoutSessionDB]
    
    hsqldb -->|contains| db_helper
    hsqldb -->|contains| db_exercise[ExerciseHSQLDB]
    hsqldb -->|contains| db_workout[WorkoutHSQLDB]
    hsqldb -->|contains| db_session[WorkoutSessionHSQLDB]
    
    test_suites -->|contains| all_tests[AllTests]
    test_suites -->|contains| integration_suite[IntegrationTestSuite]
```

> For more details on implementation, refer to the codebase and [architecture.svg](architecture.svg) diagram.