package com.fitflow.trainer.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.trainer.dto.TrainerRequest;
import com.fitflow.trainer.dto.TrainerResponse;
import com.fitflow.trainer.service.TrainerService;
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
@RequestMapping("/trainers")
@RequiredArgsConstructor
@Tag(name = "Trainer Management", description = "Manage trainer profiles and activation status")

public class TrainerController {

    private final TrainerService trainerService;

    @Operation(summary = "Create trainer")
    
    @PostMapping
    public ResponseEntity<ApiResponse<TrainerResponse>> createTrainer(
            @Valid @RequestBody TrainerRequest request
    ) {
        TrainerResponse response = trainerService.createTrainer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Trainer created successfully", response));
    }

    @Operation(summary = "Get all trainers")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<TrainerResponse>>> getAllTrainers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Trainers retrieved successfully",
                        trainerService.getAllTrainers(page, size, sortBy, direction, search, active))
        );
    }

    @Operation(summary = "Get trainer by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TrainerResponse>> getTrainerById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Trainer retrieved successfully", trainerService.getTrainerById(id))
        );
    }

    @Operation(summary = "Update trainer")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TrainerResponse>> updateTrainer(
            @PathVariable Long id,
            @Valid @RequestBody TrainerRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Trainer updated successfully", trainerService.updateTrainer(id, request))
        );
    }

    @Operation(summary = "Deactivate trainer")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<TrainerResponse>> deleteTrainer(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Trainer deactivated successfully", trainerService.deleteTrainer(id))
        );
    }
}
