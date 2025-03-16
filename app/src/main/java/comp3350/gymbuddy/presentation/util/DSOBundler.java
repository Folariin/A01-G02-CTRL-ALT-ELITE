package comp3350.gymbuddy.presentation.util;

import android.os.Bundle;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import comp3350.gymbuddy.logic.managers.ExerciseManager;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.Tag;
import comp3350.gymbuddy.objects.WorkoutItem;
public class DSOBundler {
    /**
     * Converts a WorkoutItem into a Bundle for easy storage and transfer.
     *
     * @param workoutItem The WorkoutItem to be bundled.
     * @return A Bundle containing the workout item data, or null if workoutItem is null.
     */
    public @Nullable Bundle bundleWorkoutItem(WorkoutItem workoutItem) {
        Bundle result = null;

        if (workoutItem != null) {
            result = new Bundle();

            // Store basic workout item properties
            result.putInt("exerciseID", workoutItem.getExercise().getID());
            result.putInt("sets", workoutItem.getSets());

            // Store additional properties based on workout item type
            if (workoutItem.isTimeBased()) {
                result.putDouble("time", workoutItem.getTime());
            } else {
                result.putInt("reps", workoutItem.getReps());

                // Only store weight if the exercise involves weights
                if (workoutItem.getExercise().hasWeight()) {
                    result.putDouble("weight", workoutItem.getWeight());
                }
            }
        }

        return result;
    }

    /**
     * Reconstructs a WorkoutItem from a given Bundle.
     *
     * @param bundle The Bundle containing workout item data.
     * @return A WorkoutItem object reconstructed from the bundle, or null if invalid data is found.
     */
    public @Nullable WorkoutItem unbundleWorkoutItem(Bundle bundle) {
        WorkoutItem result = null;

        if (bundle != null) {
            // Extract stored values from the bundle
            int exerciseId = bundle.getInt("exerciseID", -1);
            int sets = bundle.getInt("sets", -1);
            int reps = bundle.getInt("reps", -1);
            double weight = bundle.getDouble("weight", 0.0);
            double time = bundle.getDouble("time", 0.0);

            // Retrieve the exercise object using the exercise ID
            var exerciseManager = new ExerciseManager(true);
            var exercise = exerciseManager.getExerciseByID(exerciseId);

            result = new WorkoutItem(exercise, sets, reps, weight, time);
        }

        return result;
    }

    public Bundle bundleExercise(Exercise exercise){
        Bundle result = null;

        if(exercise != null){
            result = new Bundle();
            result.putString("name", exercise.getName());

            List<Tag> tagList = exercise.getTags();
            result.putInt("tagCount", tagList.size());

            for(int i=0; i<tagList.size(); i++){
                result.putString("tagName" + i, tagList.get(i).getName());
            }

            result.putString("instructions", exercise.getInstructions());
            result.putString("imagePath", exercise.getImagePath());
            result.putBoolean("isTimeBased", exercise.isTimeBased());
            result.putBoolean("hasWeight", exercise.hasWeight());
            result.putBoolean("isCustom", exercise.isCustom());
        }

        return result;
    }

    public Exercise unbundleExercise(Bundle bundle){
        Exercise result = null;

        if(bundle != null){
            ExerciseManager exerciseManager = new ExerciseManager(true);
            String name = bundle.getString("name");

            List<Tag> tagList = new ArrayList<>();
            int tagCount = bundle.getInt("tagCount");

            for(int i=0; i<tagCount; i++){
                String tagName = bundle.getString("tagName" + i);

                tagList.add(exerciseManager.getExerciseTagByName(tagName));
            }

            String instructions = bundle.getString("instructions");
            String imagePath = bundle.getString("imagePath");
            boolean isTimeBased = bundle.getBoolean("isTimeBased");
            boolean hasWeight = bundle.getBoolean("hasWeight");
            boolean isCustom = bundle.getBoolean("isCustom");

            result = new Exercise(-1, name, tagList, instructions, imagePath, isTimeBased, hasWeight);
            result.setCustom(isCustom);
        }

        return result;
    }
}