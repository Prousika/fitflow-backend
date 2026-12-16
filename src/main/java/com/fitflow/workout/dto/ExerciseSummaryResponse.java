package com.fitflow.workout.dto;

import com.fitflow.workout.enums.DifficultyLevel;
import com.fitflow.workout.enums.MuscleGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseSummaryResponse {

    private Long id;
    private String exerciseName;
    private MuscleGroup muscleGroup;
    private String equipment;
    private DifficultyLevel difficulty;
}
