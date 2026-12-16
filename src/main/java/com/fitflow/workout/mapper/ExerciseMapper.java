package com.fitflow.workout.mapper;

import com.fitflow.workout.dto.ExerciseRequest;
import com.fitflow.workout.dto.ExerciseResponse;
import com.fitflow.workout.dto.ExerciseSummaryResponse;
import com.fitflow.workout.entity.Exercise;
import org.springframework.stereotype.Component;

@Component
public class ExerciseMapper {

    public Exercise toEntity(ExerciseRequest request) {
        Exercise exercise = new Exercise();
        updateEntity(request, exercise);
        return exercise;
    }

    public void updateEntity(ExerciseRequest request, Exercise exercise) {
        exercise.setExerciseName(request.getExerciseName().trim());
        exercise.setMuscleGroup(request.getMuscleGroup());
        exercise.setEquipment(request.getEquipment());
        exercise.setDifficulty(request.getDifficulty());
        exercise.setInstructions(request.getInstructions());
    }

    public ExerciseResponse toResponse(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getExerciseName(),
                exercise.getMuscleGroup(),
                exercise.getEquipment(),
                exercise.getDifficulty(),
                exercise.getInstructions(),
                exercise.getIsActive()
        );
    }

    public ExerciseSummaryResponse toSummaryResponse(Exercise exercise) {
        return new ExerciseSummaryResponse(
                exercise.getId(),
                exercise.getExerciseName(),
                exercise.getMuscleGroup(),
                exercise.getEquipment(),
                exercise.getDifficulty()
        );
    }
}
