package com.fitflow.progress.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.progress.dto.ProgressRequest;
import com.fitflow.progress.dto.ProgressResponse;
import com.fitflow.progress.service.ProgressService;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProgressResponse>> createProgress(
            @Valid @RequestBody ProgressRequest request
    ) {
        ProgressResponse progress = progressService.createProgress(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Progress record created successfully", progress));
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressResponse>> getProgressById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress record retrieved successfully", progressService.getProgressById(id))
        );
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressResponse>> deleteProgress(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress record deleted successfully", progressService.deleteProgress(id))
        );
    }
}
