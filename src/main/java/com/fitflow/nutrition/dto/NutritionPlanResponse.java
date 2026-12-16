package com.fitflow.nutrition.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NutritionPlanResponse {

    private Long id;
    private Long trainerId;
    private String name;
    private String description;
    private Integer dailyCalories;
    private Integer proteinGrams;
    private BigDecimal waterLiters;
    private Boolean isActive;
}
