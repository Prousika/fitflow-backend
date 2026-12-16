package com.fitflow.nutrition.dto;

import com.fitflow.nutrition.entity.NutritionMeal.MealType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NutritionMealRequest {

    @NotNull
    private Long planId;

    @NotNull
    private MealType mealType;

    @NotBlank
    @Size(max = 100)
    private String foodName;

    @Size(max = 50)
    private String quantity;

    @PositiveOrZero
    @Digits(integer = 4, fraction = 1)
    private BigDecimal proteinGrams;

    @PositiveOrZero
    @Digits(integer = 4, fraction = 1)
    private BigDecimal carbsGrams;

    @PositiveOrZero
    @Digits(integer = 4, fraction = 1)
    private BigDecimal fatGrams;

    @PositiveOrZero
    private Integer calories;
}
