package com.fitflow.workout.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.workout.dto.AssignedWorkoutRequest;
import com.fitflow.workout.dto.AssignedWorkoutResponse;
import com.fitflow.workout.dto.AssignedWorkoutSummaryResponse;
import com.fitflow.workout.entity.AssignedWorkout.AssignedWorkoutStatus;
import com.fitflow.workout.service.AssignedWorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Workout Management", description = "Assign workouts to members and track assignment status")
public class AssignedWorkoutController {

    private final AssignedWorkoutService assignedWorkoutService;

    @Operation(summary = "Assign workout")
    
    
    @PostMapping("/api/assigned-workouts")
    public ResponseEntity<ApiResponse<AssignedWorkoutResponse>> assignWorkout(
            @Valid @RequestBody AssignedWorkoutRequest request
    ) {
        AssignedWorkoutResponse assignment = assignedWorkoutService.assignWorkout(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Workout assigned successfully", assignment));
    }

    @Operation(summary = "Get assigned workouts")
    
    
    @GetMapping("/api/assigned-workouts")
    public ResponseEntity<ApiResponse<PaginationResponse<AssignedWorkoutSummaryResponse>>> getAllAssignedWorkouts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) AssignedWorkoutStatus status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned workouts retrieved successfully",
                        assignedWorkoutService.getAllAssignedWorkouts(
                                page, size, sortBy, direction, memberId, status))
        );
    }

    @Operation(summary = "Get assignment by ID")
    
    
    @GetMapping("/api/assigned-workouts/{id}")
    public ResponseEntity<ApiResponse<AssignedWorkoutResponse>> getAssignedWorkoutById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned workout retrieved successfully",
                        assignedWorkoutService.getAssignedWorkoutById(id))
        );
    }

    @Operation(summary = "Get member workout assignments")
    
    
    @GetMapping("/api/members/{memberId}/assigned-workouts")
    public ResponseEntity<ApiResponse<PaginationResponse<AssignedWorkoutSummaryResponse>>> getAssignedWorkoutsByMember(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member assigned workouts retrieved successfully",
                        assignedWorkoutService.getAssignedWorkoutsByMember(
                                memberId, page, size, sortBy, direction))
        );
    }

    @Operation(summary = "Update assigned workout")
    
    
    @PutMapping("/api/assigned-workouts/{id}")
    public ResponseEntity<ApiResponse<AssignedWorkoutResponse>> updateAssignedWorkout(
            @PathVariable Long id,
            @Valid @RequestBody AssignedWorkoutRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned workout updated successfully",
                        assignedWorkoutService.updateAssignedWorkout(id, request))
        );
    }

    @Operation(summary = "Complete assigned workout")
    
    
    @PatchMapping("/api/assigned-workouts/{id}/complete")
    public ResponseEntity<ApiResponse<AssignedWorkoutResponse>> completeAssignedWorkout(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Workout assignment completed successfully",
                        assignedWorkoutService.completeAssignedWorkout(id))
        );
    }

    @Operation(summary = "Delete assigned workout")
    
    
    @DeleteMapping("/api/assigned-workouts/{id}")
    public ResponseEntity<ApiResponse<AssignedWorkoutResponse>> deleteAssignedWorkout(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Assigned workout deleted successfully",
                        assignedWorkoutService.deleteAssignedWorkout(id))
        );
    }
}
