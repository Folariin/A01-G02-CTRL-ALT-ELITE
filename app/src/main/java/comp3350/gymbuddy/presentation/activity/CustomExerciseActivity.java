package comp3350.gymbuddy.presentation.activity;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import comp3350.gymbuddy.databinding.ActivityCustomExerciseBinding;
import comp3350.gymbuddy.logic.managers.ExerciseManager;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.presentation.fragments.CustomExerciseFragment;
import comp3350.gymbuddy.presentation.util.DSOBundler;


public class CustomExerciseActivity extends AppCompatActivity{
    private ActivityCustomExerciseBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceBundle){
        super.onCreate(savedInstanceBundle);
        binding = ActivityCustomExerciseBinding.inflate(getLayoutInflater());

        getSupportFragmentManager().setFragmentResultListener("custom_exercise", this, this::handleCustomExerciseResult);

        setContentView(binding.getRoot());
    }

    public void onClickFAB(View v){
        CustomExerciseFragment dialog = new CustomExerciseFragment();
        dialog.show(getSupportFragmentManager(), "custom_exercise_dialog");
    }

    private void handleCustomExerciseResult(String requestKey, Bundle bundle){
        ExerciseManager exerciseManager = new ExerciseManager(true);
        DSOBundler bundler = new DSOBundler();
        Exercise newExercise = bundler.unbundleExercise(bundle);

        if(newExercise != null){
            exerciseManager.insertExercise(newExercise);
        }
    }
}
