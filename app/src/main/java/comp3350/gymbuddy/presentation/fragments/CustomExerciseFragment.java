package comp3350.gymbuddy.presentation.fragments;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import comp3350.gymbuddy.R;
import comp3350.gymbuddy.databinding.DialogAddCustomExerciseBinding;
import comp3350.gymbuddy.logic.ExerciseInputValidator;
import comp3350.gymbuddy.logic.exception.InvalidInputException;
import comp3350.gymbuddy.logic.exception.InvalidNameException;
import comp3350.gymbuddy.logic.managers.ExerciseManager;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.Tag;
import comp3350.gymbuddy.presentation.PresentationConstants;
import comp3350.gymbuddy.presentation.util.DSOBundler;

public class CustomExerciseFragment extends DialogFragment {
    private DialogAddCustomExerciseBinding binding;
    private List<Tag> selectedTags;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddCustomExerciseBinding.inflate(inflater, container, false);

        // set on click listeners
        binding.btnCustomExerciseAddInstr.setOnClickListener(this::addInstruction);
        binding.btnCustomExerciseSave.setOnClickListener(this::onClickCreate);

        setTexts();
        populateTags();

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Prevent memory leaks by clearing the binding reference
    }

    private void addInstruction(View v){
        // add a new instruction layout item to the instruction container
        LayoutInflater inflater = getLayoutInflater();
        LinearLayout insertPoint = binding.llCustomExerciseInstrContainer;
        ConstraintLayout newInstr = (ConstraintLayout)inflater.inflate(R.layout.item_custom_exercise_instruction, null);
        EditText edtTxt = (EditText) newInstr.getChildAt(0);
        edtTxt.setHint(PresentationConstants.CUSTOM_EXERCISE_DIALOG_INSTR_HINT);

        // set layout parameters
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT);
        newInstr.setLayoutParams(lp);

        // add to container
        insertPoint.addView(newInstr);
    }

    private Exercise generateExercise(){
        Exercise result = null;

        // grab inputs through binding
        String name = binding.edtCustomExerciseName.getText().toString();

        List<String> instructionList = new ArrayList<>();
        ConstraintLayout instrs = binding.clCustomerExerciseInstr;
        int instrsSize = instrs.getChildCount();

        // grab all of the strings the user entered for instructions
        for(int i=0; i<instrsSize; i++){
            EditText instr = (EditText) instrs.getChildAt(i);
            instructionList.add(instr.getText().toString());
        }

        boolean isTimed = binding.chkbxCustomExerciseIsTimed.isChecked();
        boolean hasWeight = binding.chkbxCustomExerciseHasWeight.isChecked();

        // validate inputs
        ExerciseInputValidator inputValidator = new ExerciseInputValidator();
        try{
            result = inputValidator.newExercise(name, selectedTags, instructionList, null, isTimed, hasWeight, true);
        }catch(InvalidNameException e){
            binding.edtCustomExerciseName.setError(e.getMessage());
        }catch(InvalidInputException e){
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_LONG).show();
        }

        return result;
    }

    private void onClickCreate(View v){
        Exercise newExercise = generateExercise();

        if(newExercise != null){
            DSOBundler bundler = new DSOBundler();
            Bundle result = bundler.bundleExercise(newExercise);
            getParentFragmentManager().setFragmentResult("custom_exercise_dialog", result);
            dismiss();
        }
    }

    private void setTexts(){
        binding.txtCustomExerciseTitle.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_TITLE);
        binding.txtCustomExerciseNameHeader.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_NAME_HEADER);
        binding.edtCustomExerciseName.setHint(PresentationConstants.CUSTOM_EXERCISE_DIALOG_NAME_HINT);
        binding.txtCustomExerciseInstrHeader.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_INSTR_HEADER);
        binding.edtCustomExerciseInstr.setHint(PresentationConstants.CUSTOM_EXERCISE_DIALOG_INSTR_HINT);
        binding.btnCustomExerciseAddInstr.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_ADD_INSTR_BTN);
        binding.chkbxCustomExerciseIsTimed.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_IS_TIMED_CHKBX);
        binding.chkbxCustomExerciseHasWeight.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_HAS_WEIGHT_CHKBX);
        binding.txtCustomExerciseTagsHeader.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_TAGS_HEADER);
        binding.btnCustomExerciseSave.setText(PresentationConstants.CUSTOM_EXERCISE_DIALOG_SAVE_BTN);
    }

    private void populateTags(){
        selectedTags = new ArrayList<>();
        ChipGroup chipGroup = binding.chipsCustomExerciseTags;
        ExerciseManager exerciseManager = new ExerciseManager(true);
        List<Tag> tags = exerciseManager.getAllExerciseTags();

        for(Tag t : tags){
            Chip chip = new Chip(requireContext());

            chip.setText(t.getName());
            chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor(t.getBgColor())));
            chip.setTextColor(ColorStateList.valueOf(Color.parseColor(t.getTextColor())));
            chip.setCheckable(true);

            chip.setTag(t);

            if(t.getName().equalsIgnoreCase("custom")){
                chip.setClickable(false);
                chip.setChecked(true);
                chipGroup.addView(chip, 0);
                onTagClick(chip);
            }
            else{
                chip.setClickable(true);
                chip.setOnClickListener(this::onTagClick);
                chipGroup.addView(chip);
            }
        }
    }

    private void onTagClick(View v){
        Chip chip = (Chip) v;

        if(!chip.isChecked()){
            selectedTags.remove((Tag)chip.getTag());
            chip.setChecked(false);
        }
        else{
            selectedTags.add((Tag)chip.getTag());
            chip.setChecked(true);
        }
    }
}
