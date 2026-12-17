package com.fitflow.workout.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.workout.dto.ExerciseRequest;
import com.fitflow.workout.dto.ExerciseResponse;
import com.fitflow.workout.dto.ExerciseSummaryResponse;
import com.fitflow.workout.service.ExerciseService;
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
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
@Tag(name = "Exercise Management", description = "Create, browse, update, and deactivate exercise definitions")
public class ExerciseController {

    private final ExerciseService exerciseService;

    @Operation(summary = "Create exercise")
    
    
    @PostMapping
    public ResponseEntity<ApiResponse<ExerciseResponse>> createExercise(
            @Valid @RequestBody ExerciseRequest request
    ) {
        ExerciseResponse exercise = exerciseService.createExercise(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Exercise created successfully", exercise));
    }

    @Operation(summary = "Get all exercises")
    
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<ExerciseSummaryResponse>>> getAllExercises(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Exercises retrieved successfully",
                        exerciseService.getAllExercises(page, size, sortBy, direction, search))
        );
    }

    @Operation(summary = "Get exercise by ID")
    
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExerciseResponse>> getExerciseById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Exercise retrieved successfully", exerciseService.getExerciseById(id))
        );
    }

    @Operation(summary = "Update exercise")
    
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExerciseResponse>> updateExercise(
            @PathVariable Long id,
            @Valid @RequestBody ExerciseRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Exercise updated successfully", exerciseService.updateExercise(id, request))
        );
    }

    @Operation(summary = "Deactivate exercise")
    
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ExerciseResponse>> deleteExercise(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Exercise deactivated successfully", exerciseService.deleteExercise(id))
        );
    }
}
