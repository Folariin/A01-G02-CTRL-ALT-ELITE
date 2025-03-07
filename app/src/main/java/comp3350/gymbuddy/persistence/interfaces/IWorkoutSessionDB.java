package comp3350.gymbuddy.persistence.interfaces;

import java.util.List;

import comp3350.gymbuddy.objects.WorkoutSession;
import comp3350.gymbuddy.persistence.exception.DBException;

public interface IWorkoutSessionDB {
    List<WorkoutSession> getAll() throws DBException;
    
    WorkoutSession getWorkoutSessionByid(int id) throws DBException;
    
    void saveWorkoutSession(WorkoutSession session) throws DBException;
    
    // Add the missing search method
    List<WorkoutSession> search(String searchString) throws DBException;
}
