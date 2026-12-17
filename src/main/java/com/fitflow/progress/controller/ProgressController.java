package com.fitflow.progress.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.progress.dto.ProgressRequest;
import com.fitflow.progress.dto.ProgressResponse;
import com.fitflow.progress.service.ProgressService;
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
@RequestMapping("/api/progress")
@RequiredArgsConstructor
@Tag(name = "Progress Tracking", description = "Record and review member fitness progress")

public class ProgressController {

    private final ProgressService progressService;

    @Operation(summary = "Create progress record")
    
    @PostMapping
    public ResponseEntity<ApiResponse<ProgressResponse>> createProgress(
            @Valid @RequestBody ProgressRequest request
    ) {
        ProgressResponse progress = progressService.createProgress(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Progress record created successfully", progress));
    }

    @Operation(summary = "Get progress records")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<ProgressResponse>>> getAllProgress(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long memberId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress records retrieved successfully",
                        progressService.getAllProgress(page, size, sortBy, direction, memberId))
        );
    }

    @Operation(summary = "Get progress by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressResponse>> getProgressById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress record retrieved successfully", progressService.getProgressById(id))
        );
    }

    @Operation(summary = "Get member progress history")
    
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<PaginationResponse<ProgressResponse>>> getProgressHistory(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member progress history retrieved successfully",
                        progressService.getProgressHistoryByMember(memberId, page, size, sortBy, direction))
        );
    }

    @Operation(summary = "Update progress record")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressResponse>> updateProgress(
            @PathVariable Long id,
            @Valid @RequestBody ProgressRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress record updated successfully",
                        progressService.updateProgress(id, request))
        );
    }

    @Operation(summary = "Delete progress record")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressResponse>> deleteProgress(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress record deleted successfully", progressService.deleteProgress(id))
        );
    }
}
