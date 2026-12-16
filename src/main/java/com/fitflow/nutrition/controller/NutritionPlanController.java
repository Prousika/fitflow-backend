package com.fitflow.nutrition.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.nutrition.dto.NutritionPlanRequest;
import com.fitflow.nutrition.dto.NutritionPlanResponse;
import com.fitflow.nutrition.dto.NutritionPlanSummaryResponse;
import com.fitflow.nutrition.service.NutritionPlanService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/nutrition-plans")
@RequiredArgsConstructor
public class NutritionPlanController {

    private final NutritionPlanService nutritionPlanService;

    @PostMapping
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> createNutritionPlan(
            @Valid @RequestBody NutritionPlanRequest request
    ) {
        NutritionPlanResponse plan = nutritionPlanService.createNutritionPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Nutrition plan created successfully", plan));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NutritionPlanSummaryResponse>>> getAllNutritionPlans() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plans retrieved successfully",
                        nutritionPlanService.getAllNutritionPlans())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> getNutritionPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan retrieved successfully",
                        nutritionPlanService.getNutritionPlanById(id))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> updateNutritionPlan(
            @PathVariable Long id,
            @Valid @RequestBody NutritionPlanRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan updated successfully",
                        nutritionPlanService.updateNutritionPlan(id, request))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> deleteNutritionPlan(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan deactivated successfully",
                        nutritionPlanService.deleteNutritionPlan(id))
        );
    }
}
