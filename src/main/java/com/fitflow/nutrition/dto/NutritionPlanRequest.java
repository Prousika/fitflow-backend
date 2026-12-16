package com.fitflow.nutrition.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class NutritionPlanRequest {

    @NotNull
    private Long trainerId;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;

    @Positive
    private Integer dailyCalories;

    @PositiveOrZero
    private Integer proteinGrams;

    @PositiveOrZero
    @Digits(integer = 2, fraction = 1)
    private BigDecimal waterLiters;
}
