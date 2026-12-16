package com.fitflow.workout.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutExerciseResponse {

    private Long id;
    private Long templateId;
    private Long exerciseId;
    private String dayLabel;
    private Integer sets;
    private Integer reps;
    private Integer restSeconds;
}
