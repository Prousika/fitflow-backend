package com.fitflow.workout.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.workout.dto.WorkoutTemplateRequest;
import com.fitflow.workout.dto.WorkoutTemplateResponse;
import com.fitflow.workout.dto.WorkoutTemplateSummaryResponse;
import com.fitflow.workout.service.WorkoutTemplateService;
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
@RequestMapping("/api/workout-templates")
@RequiredArgsConstructor
@Tag(name = "Workout Management", description = "Manage reusable workout templates and retrieve their summaries")
public class WorkoutTemplateController {

    private final WorkoutTemplateService workoutTemplateService;

    @Operation(summary = "Create workout template")
    
    
    @PostMapping
    public ResponseEntity<ApiResponse<WorkoutTemplateResponse>> createWorkoutTemplate(
            @Valid @RequestBody WorkoutTemplateRequest request
    ) {
        WorkoutTemplateResponse template = workoutTemplateService.createWorkoutTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Workout template created successfully", template));
    }

    @Operation(summary = "Get workout templates")
    
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<WorkoutTemplateSummaryResponse>>> getAllWorkoutTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long trainerId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout templates retrieved successfully",
                        workoutTemplateService.getAllWorkoutTemplates(page, size, sortBy, direction, search, trainerId))
        );
    }

    @Operation(summary = "Get workout template by ID")
    
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkoutTemplateResponse>> getWorkoutTemplateById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout template retrieved successfully",
                        workoutTemplateService.getWorkoutTemplateById(id))
        );
    }

    @Operation(summary = "Update workout template")
    
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkoutTemplateResponse>> updateWorkoutTemplate(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutTemplateRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout template updated successfully",
                        workoutTemplateService.updateWorkoutTemplate(id, request))
        );
    }

    @Operation(summary = "Deactivate workout template")
    
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkoutTemplateResponse>> deleteWorkoutTemplate(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout template deactivated successfully",
                        workoutTemplateService.deleteWorkoutTemplate(id))
        );
    }
}
