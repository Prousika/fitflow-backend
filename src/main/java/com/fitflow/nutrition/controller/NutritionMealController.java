package com.fitflow.nutrition.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.nutrition.dto.NutritionMealRequest;
import com.fitflow.nutrition.dto.NutritionMealResponse;
import com.fitflow.nutrition.service.NutritionMealService;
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
@RequestMapping("/api/nutrition-meals")
@RequiredArgsConstructor
public class NutritionMealController {

    private final NutritionMealService nutritionMealService;

    @PostMapping
    public ResponseEntity<ApiResponse<NutritionMealResponse>> createNutritionMeal(
            @Valid @RequestBody NutritionMealRequest request
    ) {
        NutritionMealResponse meal = nutritionMealService.createNutritionMeal(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Nutrition meal created successfully", meal));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NutritionMealResponse>>> getAllNutritionMeals() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meals retrieved successfully",
                        nutritionMealService.getAllNutritionMeals())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionMealResponse>> getNutritionMealById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meal retrieved successfully",
                        nutritionMealService.getNutritionMealById(id))
        );
    }

    @GetMapping("/plan/{planId}")
    public ResponseEntity<ApiResponse<List<NutritionMealResponse>>> getNutritionMealsByPlanId(
            @PathVariable Long planId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan meals retrieved successfully",
                        nutritionMealService.getNutritionMealsByPlanId(planId))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionMealResponse>> updateNutritionMeal(
            @PathVariable Long id,
            @Valid @RequestBody NutritionMealRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meal updated successfully",
                        nutritionMealService.updateNutritionMeal(id, request))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionMealResponse>> deleteNutritionMeal(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meal deleted successfully",
                        nutritionMealService.deleteNutritionMeal(id))
        );
    }
}
