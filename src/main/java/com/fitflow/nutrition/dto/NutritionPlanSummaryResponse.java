package com.fitflow.nutrition.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NutritionPlanSummaryResponse {

    private Long id;
    private Long trainerId;
    private String name;
    private Integer dailyCalories;
}
