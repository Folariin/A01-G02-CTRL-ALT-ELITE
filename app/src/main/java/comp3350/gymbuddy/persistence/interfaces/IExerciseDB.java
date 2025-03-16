package comp3350.gymbuddy.persistence.interfaces;

import comp3350.gymbuddy.objects.Exercise;
import comp3350.gymbuddy.objects.Tag;
import comp3350.gymbuddy.persistence.exception.DBException;

import java.util.List;

public interface IExerciseDB extends AutoCloseable {
    List<Exercise> getAll() throws DBException;
    void insertExercise(Exercise exercise) throws DBException;

    void deleteExercise(Exercise exercise) throws DBException;

    Exercise getExerciseByID(int id) throws DBException;

    List<Tag> getAllTags() throws DBException;
}
