package com.fitflow.nutrition.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.nutrition.dto.NutritionMealRequest;
import com.fitflow.nutrition.dto.NutritionMealResponse;
import com.fitflow.nutrition.service.NutritionMealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/nutrition-meals")
@RequiredArgsConstructor
@Tag(name = "Nutrition Management", description = "Manage meals within nutrition plans")

public class NutritionMealController {

    private final NutritionMealService nutritionMealService;

    @Operation(summary = "Create nutrition meal")
    
    @PostMapping
    public ResponseEntity<ApiResponse<NutritionMealResponse>> createNutritionMeal(
            @Valid @RequestBody NutritionMealRequest request
    ) {
        NutritionMealResponse meal = nutritionMealService.createNutritionMeal(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Nutrition meal created successfully", meal));
    }

    @Operation(summary = "Get nutrition meals")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<NutritionMealResponse>>> getAllNutritionMeals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long planId,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meals retrieved successfully",
                        nutritionMealService.getAllNutritionMeals(
                                page, size, sortBy, direction, planId, search))
        );
    }

    @Operation(summary = "Get nutrition meal by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionMealResponse>> getNutritionMealById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meal retrieved successfully",
                        nutritionMealService.getNutritionMealById(id))
        );
    }

    @Operation(summary = "Get meals by nutrition plan")
    
    @GetMapping("/plan/{planId}")
    public ResponseEntity<ApiResponse<PaginationResponse<NutritionMealResponse>>> getNutritionMealsByPlanId(
            @PathVariable Long planId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan meals retrieved successfully",
                        nutritionMealService.getNutritionMealsByPlanId(
                                planId, page, size, sortBy, direction, search))
        );
    }

    @Operation(summary = "Update nutrition meal")
    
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

    @Operation(summary = "Delete nutrition meal")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionMealResponse>> deleteNutritionMeal(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition meal deleted successfully",
                        nutritionMealService.deleteNutritionMeal(id))
        );
    }
}
