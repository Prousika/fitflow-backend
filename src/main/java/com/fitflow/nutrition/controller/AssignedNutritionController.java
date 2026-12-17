package com.fitflow.nutrition.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.nutrition.dto.AssignedNutritionRequest;
import com.fitflow.nutrition.dto.AssignedNutritionResponse;
import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import com.fitflow.nutrition.service.AssignedNutritionService;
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
@RequestMapping("/api/assigned-nutrition")
@RequiredArgsConstructor
@Tag(name = "Nutrition Management", description = "Assign nutrition plans to members and track assignment status")

public class AssignedNutritionController {

    private final AssignedNutritionService assignedNutritionService;

    @Operation(summary = "Assign nutrition plan")
    
    @PostMapping
    public ResponseEntity<ApiResponse<AssignedNutritionResponse>> createAssignedNutrition(
            @Valid @RequestBody AssignedNutritionRequest request
    ) {
        AssignedNutritionResponse assignment = assignedNutritionService.createAssignedNutrition(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Nutrition plan assigned successfully", assignment));
    }

    @Operation(summary = "Get assigned nutrition")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<AssignedNutritionResponse>>> getAllAssignedNutrition(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long trainerId,
            @RequestParam(required = false) AssignedNutritionStatus status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned nutrition retrieved successfully",
                        assignedNutritionService.getAllAssignedNutrition(
                                page, size, sortBy, direction, memberId, trainerId, status))
        );
    }

    @Operation(summary = "Get nutrition assignment by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignedNutritionResponse>> getAssignedNutritionById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned nutrition retrieved successfully",
                        assignedNutritionService.getAssignedNutritionById(id))
        );
    }

    @Operation(summary = "Get member nutrition assignments")
    
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<PaginationResponse<AssignedNutritionResponse>>> getAssignedNutritionByMemberId(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) AssignedNutritionStatus status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member assigned nutrition retrieved successfully",
                        assignedNutritionService.getAssignedNutritionByMemberId(
                                memberId, page, size, sortBy, direction, status))
        );
    }

    @Operation(summary = "Update nutrition assignment")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignedNutritionResponse>> updateAssignedNutrition(
            @PathVariable Long id,
            @Valid @RequestBody AssignedNutritionRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned nutrition updated successfully",
                        assignedNutritionService.updateAssignedNutrition(id, request))
        );
    }

    @Operation(summary = "Delete nutrition assignment")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignedNutritionResponse>> deleteAssignedNutrition(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned nutrition deleted successfully",
                        assignedNutritionService.deleteAssignedNutrition(id))
        );
    }
}
