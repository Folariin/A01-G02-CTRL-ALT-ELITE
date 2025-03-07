package comp3350.gymbuddy.objects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WorkoutProfile {
    private int id;
    private String name;
    private final String iconPath;
    private final List<WorkoutItem> workoutItems;

    // Constructor for creating a new profile (before saving to DB), also use with stubs
    public WorkoutProfile(String name, String iconPath, List<WorkoutItem> workoutItems) {
        this.id = -1; // Default value before being assigned by the database
        this.name = name;
        this.iconPath = iconPath;
        this.workoutItems = workoutItems;
    }

    // Constructor for loading from DB (with an existing ID)
    public WorkoutProfile(int id, String name, String iconPath, List<WorkoutItem> workoutItems) {
        this.id = id;
        this.name = name;
        this.iconPath = iconPath;
        this.workoutItems = workoutItems;
    }

   public WorkoutProfile(String newTestProfile, String s) {
       this.id = -1; // Default value before being assigned by the database
       this.name = newTestProfile;

       // Use default resource if iconPath is null or empty
       if (s == null || s.isEmpty()) {
           this.iconPath = "app/src/main/res/drawable/ic_default_workout.xml";
       } else {
           this.iconPath = s;
       }

       this.workoutItems = new ArrayList<>();
   }

    public int getId() {
        return id;
    }

    public void setId(int id) { // Allows setting ID after inserting into DB
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIconPath() {
        return this.iconPath;
    }

    public List<WorkoutItem> getWorkoutItems() {
        return Collections.unmodifiableList(workoutItems);
    }

    public void setWorkoutItems(List<WorkoutItem> workoutItems) {
        if (workoutItems != null) {
            this.workoutItems.clear();
            this.workoutItems.addAll(workoutItems);
        }
    }
}
