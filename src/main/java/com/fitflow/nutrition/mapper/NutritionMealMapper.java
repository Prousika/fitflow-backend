package com.fitflow.nutrition.mapper;

import com.fitflow.nutrition.dto.NutritionMealRequest;
import com.fitflow.nutrition.dto.NutritionMealResponse;
import com.fitflow.nutrition.entity.NutritionMeal;
import com.fitflow.nutrition.entity.NutritionPlan;
import org.springframework.stereotype.Component;

@Component
public class NutritionMealMapper {

    public NutritionMeal toEntity(NutritionMealRequest request, NutritionPlan plan) {
        NutritionMeal meal = new NutritionMeal();
        updateEntity(request, meal, plan);
        return meal;
    }

    public void updateEntity(NutritionMealRequest request, NutritionMeal meal, NutritionPlan plan) {
        meal.setPlan(plan);
        meal.setMealType(request.getMealType());
        meal.setFoodName(request.getFoodName().trim());
        meal.setQuantity(request.getQuantity());
        meal.setProteinGrams(request.getProteinGrams());
        meal.setCarbsGrams(request.getCarbsGrams());
        meal.setFatGrams(request.getFatGrams());
        meal.setCalories(request.getCalories());
    }

    public NutritionMealResponse toResponse(NutritionMeal meal) {
        return new NutritionMealResponse(
                meal.getId(),
                meal.getPlan().getId(),
                meal.getMealType(),
                meal.getFoodName(),
                meal.getQuantity(),
                meal.getProteinGrams(),
                meal.getCarbsGrams(),
                meal.getFatGrams(),
                meal.getCalories()
        );
    }
}
