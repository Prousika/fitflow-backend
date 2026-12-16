package com.fitflow.workout.dto;

import com.fitflow.workout.enums.DifficultyLevel;
import com.fitflow.workout.enums.MuscleGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseRequest {

    @NotBlank
    @Size(max = 100)
    private String exerciseName;

    private MuscleGroup muscleGroup;

    @Size(max = 50)
    private String equipment;

    private DifficultyLevel difficulty;

    private String instructions;
}
