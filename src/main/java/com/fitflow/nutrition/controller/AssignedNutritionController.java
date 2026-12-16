package com.fitflow.nutrition.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.nutrition.dto.AssignedNutritionRequest;
import com.fitflow.nutrition.dto.AssignedNutritionResponse;
import com.fitflow.nutrition.service.AssignedNutritionService;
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
@RequestMapping("/api/assigned-nutrition")
@RequiredArgsConstructor
public class AssignedNutritionController {

    private final AssignedNutritionService assignedNutritionService;

    @PostMapping
    public ResponseEntity<ApiResponse<AssignedNutritionResponse>> createAssignedNutrition(
            @Valid @RequestBody AssignedNutritionRequest request
    ) {
        AssignedNutritionResponse assignment = assignedNutritionService.createAssignedNutrition(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Nutrition plan assigned successfully", assignment));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AssignedNutritionResponse>>> getAllAssignedNutrition() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned nutrition retrieved successfully",
                        assignedNutritionService.getAllAssignedNutrition())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssignedNutritionResponse>> getAssignedNutritionById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned nutrition retrieved successfully",
                        assignedNutritionService.getAssignedNutritionById(id))
        );
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<List<AssignedNutritionResponse>>> getAssignedNutritionByMemberId(
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member assigned nutrition retrieved successfully",
                        assignedNutritionService.getAssignedNutritionByMemberId(memberId))
        );
    }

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
