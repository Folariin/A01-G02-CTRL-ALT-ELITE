package comp3350.gymbuddy.logic;

import java.util.List;

import comp3350.gymbuddy.logic.exception.InvalidInputException;
import comp3350.gymbuddy.logic.exception.InvalidNameException;
import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.Tag;

public class ExerciseInputValidator {
    public Exercise newExercise(String name, List<Tag> tags, List<String> instructions, String imagePath, boolean isTimeBased, boolean hasWeight, boolean isCustom){
        if(name.isEmpty()){
            throw new InvalidNameException("Name must be provided.");
        }

        if(instructions.isEmpty()){
            throw new InvalidInputException("Instructions must be provided.");
        }
        else{
            for(String i : instructions){
                if(i.isEmpty()){
                    throw new InvalidInputException("Instructions must be provided.");
                }
            }
        }

        String instructionString = "";
        for(String i : instructions){
            instructionString += i;
            instructionString += "\n";
        }

        Exercise newExercise = new Exercise(-1, name, tags, instructionString, imagePath, isTimeBased, hasWeight);
        newExercise.setCustom(true);

        return newExercise;
    }
}
