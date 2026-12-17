package com.fitflow.nutrition.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.nutrition.dto.NutritionPlanRequest;
import com.fitflow.nutrition.dto.NutritionPlanResponse;
import com.fitflow.nutrition.dto.NutritionPlanSummaryResponse;
import com.fitflow.nutrition.service.NutritionPlanService;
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
@RequestMapping("/api/nutrition-plans")
@RequiredArgsConstructor
@Tag(name = "Nutrition Management", description = "Manage nutrition plans and browse plans created by trainers")

public class NutritionPlanController {

    private final NutritionPlanService nutritionPlanService;

    @Operation(summary = "Create nutrition plan")
    
    @PostMapping
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> createNutritionPlan(
            @Valid @RequestBody NutritionPlanRequest request
    ) {
        NutritionPlanResponse plan = nutritionPlanService.createNutritionPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Nutrition plan created successfully", plan));
    }

    @Operation(summary = "Get nutrition plans")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<NutritionPlanSummaryResponse>>> getAllNutritionPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long trainerId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plans retrieved successfully",
                        nutritionPlanService.getAllNutritionPlans(page, size, sortBy, direction, search, trainerId))
        );
    }

    @Operation(summary = "Get nutrition plan by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> getNutritionPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan retrieved successfully",
                        nutritionPlanService.getNutritionPlanById(id))
        );
    }

    @Operation(summary = "Update nutrition plan")
    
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

    @Operation(summary = "Deactivate nutrition plan")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<NutritionPlanResponse>> deleteNutritionPlan(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Nutrition plan deactivated successfully",
                        nutritionPlanService.deleteNutritionPlan(id))
        );
    }
}
