package com.fitflow.membership.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.membership.dto.MembershipRequest;
import com.fitflow.membership.dto.MembershipResponse;
import com.fitflow.membership.dto.MembershipSummaryResponse;
import com.fitflow.membership.entity.Membership.MembershipStatus;
import com.fitflow.membership.service.MembershipService;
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
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
@Tag(name = "Membership Management", description = "Manage member subscriptions and membership status")

public class MembershipController {

    private final MembershipService membershipService;

    @Operation(summary = "Create membership")
    
    @PostMapping
    public ResponseEntity<ApiResponse<MembershipResponse>> createMembership(
            @Valid @RequestBody MembershipRequest request
    ) {
        MembershipResponse membership = membershipService.createMembership(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Membership created successfully", membership));
    }

    @Operation(summary = "Get all memberships")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<MembershipResponse>>> getAllMemberships(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) MembershipStatus status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Memberships retrieved successfully",
                        membershipService.getAllMemberships(page, size, sortBy, direction, memberId, status))
        );
    }

    @Operation(summary = "Get membership by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipResponse>> getMembershipById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership retrieved successfully", membershipService.getMembershipById(id))
        );
    }

    @Operation(summary = "Get memberships by member")
    
    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<PaginationResponse<MembershipSummaryResponse>>> getMembershipsByMemberId(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member memberships retrieved successfully",
                        membershipService.getMembershipsByMemberId(memberId, page, size, sortBy, direction))
        );
    }

    @Operation(summary = "Update membership")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipResponse>> updateMembership(
            @PathVariable Long id,
            @Valid @RequestBody MembershipRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership updated successfully",
                        membershipService.updateMembership(id, request))
        );
    }

    @Operation(summary = "Cancel membership")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipResponse>> deleteMembership(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership cancelled successfully",
                        membershipService.cancelMembership(id))
        );
    }
}
