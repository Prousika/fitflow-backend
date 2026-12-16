package com.fitflow.nutrition.dto;

import com.fitflow.nutrition.entity.NutritionMeal.MealType;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NutritionMealResponse {

    private Long id;
    private Long planId;
    private MealType mealType;
    private String foodName;
    private String quantity;
    private BigDecimal proteinGrams;
    private BigDecimal carbsGrams;
    private BigDecimal fatGrams;
    private Integer calories;
}
