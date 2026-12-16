package com.fitflow.workout.dto;

import com.fitflow.workout.enums.DifficultyLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutTemplateResponse {

    private Long id;
    private Long trainerId;
    private String name;
    private String description;
    private DifficultyLevel level;
    private Boolean isActive;
}
