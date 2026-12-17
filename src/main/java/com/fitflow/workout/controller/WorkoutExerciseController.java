package com.fitflow.workout.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.workout.dto.WorkoutExerciseRequest;
import com.fitflow.workout.dto.WorkoutExerciseResponse;
import com.fitflow.workout.dto.WorkoutExerciseSummaryResponse;
import com.fitflow.workout.service.WorkoutExerciseService;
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
@RequiredArgsConstructor
@Tag(name = "Workout Management", description = "Manage exercises associated with workout templates")
public class WorkoutExerciseController {

    private final WorkoutExerciseService workoutExerciseService;

    @Operation(summary = "Create workout exercise")
    
    
    @PostMapping("/api/workout-exercises")
    public ResponseEntity<ApiResponse<WorkoutExerciseResponse>> createWorkoutExercise(
            @Valid @RequestBody WorkoutExerciseRequest request
    ) {
        WorkoutExerciseResponse workoutExercise = workoutExerciseService.createWorkoutExercise(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Workout exercise created successfully", workoutExercise));
    }

    @Operation(summary = "Get workout exercises")
    
    
    @GetMapping("/api/workout-exercises")
    public ResponseEntity<ApiResponse<PaginationResponse<WorkoutExerciseResponse>>> getAllWorkoutExercises(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long templateId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout exercises retrieved successfully",
                        workoutExerciseService.getAllWorkoutExercises(page, size, sortBy, direction, templateId))
        );
    }

    @Operation(summary = "Get workout exercise by ID")
    
    
    @GetMapping("/api/workout-exercises/{id}")
    public ResponseEntity<ApiResponse<WorkoutExerciseResponse>> getWorkoutExerciseById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout exercise retrieved successfully",
                        workoutExerciseService.getWorkoutExerciseById(id))
        );
    }

    @Operation(summary = "Update workout exercise")
    
    
    @PutMapping("/api/workout-exercises/{id}")
    public ResponseEntity<ApiResponse<WorkoutExerciseResponse>> updateWorkoutExercise(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutExerciseRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout exercise updated successfully",
                        workoutExerciseService.updateWorkoutExercise(id, request))
        );
    }

    @Operation(summary = "Delete workout exercise")
    
    
    @DeleteMapping("/api/workout-exercises/{id}")
    public ResponseEntity<ApiResponse<WorkoutExerciseResponse>> deleteWorkoutExercise(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout exercise deleted successfully",
                        workoutExerciseService.deleteWorkoutExercise(id))
        );
    }

    @Operation(summary = "Get exercises by template")
    
    
    @GetMapping("/api/workout-templates/{templateId}/exercises")
    public ResponseEntity<ApiResponse<PaginationResponse<WorkoutExerciseSummaryResponse>>> getWorkoutExercisesByTemplateId(
            @PathVariable Long templateId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Template exercises retrieved successfully",
                        workoutExerciseService.getWorkoutExercisesByTemplateId(
                                templateId, page, size, sortBy, direction))
        );
    }
}
