package com.fitflow.nutrition.mapper;

import com.fitflow.nutrition.dto.NutritionPlanRequest;
import com.fitflow.nutrition.dto.NutritionPlanResponse;
import com.fitflow.nutrition.dto.NutritionPlanSummaryResponse;
import com.fitflow.nutrition.entity.NutritionPlan;
import com.fitflow.trainer.entity.Trainer;
import org.springframework.stereotype.Component;

@Component
public class NutritionPlanMapper {

    public NutritionPlan toEntity(NutritionPlanRequest request, Trainer trainer) {
        NutritionPlan plan = new NutritionPlan();
        updateEntity(request, plan, trainer);
        return plan;
    }

    public void updateEntity(NutritionPlanRequest request, NutritionPlan plan, Trainer trainer) {
        plan.setTrainer(trainer);
        plan.setName(request.getName().trim());
        plan.setDescription(request.getDescription());
        plan.setDailyCalories(request.getDailyCalories());
        plan.setProteinGrams(request.getProteinGrams());
        plan.setWaterLiters(request.getWaterLiters());
    }

    public NutritionPlanResponse toResponse(NutritionPlan plan) {
        return new NutritionPlanResponse(
                plan.getId(),
                plan.getTrainer().getId(),
                plan.getName(),
                plan.getDescription(),
                plan.getDailyCalories(),
                plan.getProteinGrams(),
                plan.getWaterLiters(),
                plan.getIsActive()
        );
    }

    public NutritionPlanSummaryResponse toSummaryResponse(NutritionPlan plan) {
        return new NutritionPlanSummaryResponse(
                plan.getId(),
                plan.getTrainer().getId(),
                plan.getName(),
                plan.getDailyCalories()
        );
    }
}
