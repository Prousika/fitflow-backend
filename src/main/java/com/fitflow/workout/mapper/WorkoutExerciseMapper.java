package com.fitflow.workout.mapper;

import com.fitflow.workout.dto.WorkoutExerciseRequest;
import com.fitflow.workout.dto.WorkoutExerciseResponse;
import com.fitflow.workout.dto.WorkoutExerciseSummaryResponse;
import com.fitflow.workout.entity.Exercise;
import com.fitflow.workout.entity.WorkoutExercise;
import com.fitflow.workout.entity.WorkoutTemplate;
import org.springframework.stereotype.Component;

@Component
public class WorkoutExerciseMapper {

    public WorkoutExercise toEntity(
            WorkoutExerciseRequest request,
            WorkoutTemplate template,
            Exercise exercise
    ) {
        WorkoutExercise workoutExercise = new WorkoutExercise();
        updateEntity(request, workoutExercise, template, exercise);
        return workoutExercise;
    }

    public void updateEntity(
            WorkoutExerciseRequest request,
            WorkoutExercise workoutExercise,
            WorkoutTemplate template,
            Exercise exercise
    ) {
        workoutExercise.setTemplate(template);
        workoutExercise.setExercise(exercise);
        workoutExercise.setDayLabel(request.getDayLabel());
        workoutExercise.setSets(request.getSets());
        workoutExercise.setReps(request.getReps());
        workoutExercise.setRestSeconds(request.getRestSeconds());
    }

    public WorkoutExerciseResponse toResponse(WorkoutExercise workoutExercise) {
        return new WorkoutExerciseResponse(
                workoutExercise.getId(),
                workoutExercise.getTemplate().getId(),
                workoutExercise.getExercise().getId(),
                workoutExercise.getDayLabel(),
                workoutExercise.getSets(),
                workoutExercise.getReps(),
                workoutExercise.getRestSeconds()
        );
    }

    public WorkoutExerciseSummaryResponse toSummaryResponse(WorkoutExercise workoutExercise) {
        return new WorkoutExerciseSummaryResponse(
                workoutExercise.getId(),
                workoutExercise.getExercise().getId(),
                workoutExercise.getDayLabel(),
                workoutExercise.getSets(),
                workoutExercise.getReps(),
                workoutExercise.getRestSeconds()
        );
    }
}
