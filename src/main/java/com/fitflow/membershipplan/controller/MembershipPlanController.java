package com.fitflow.membershipplan.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.membershipplan.dto.MembershipPlanRequest;
import com.fitflow.membershipplan.dto.MembershipPlanResponse;
import com.fitflow.membershipplan.service.MembershipPlanService;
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
@RequestMapping("/api/membership-plans")
@RequiredArgsConstructor
@Tag(name = "Membership Plan Management", description = "Manage membership plans available to members")

public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    @Operation(summary = "Create membership plan")
    
    @PostMapping
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> createMembershipPlan(
            @Valid @RequestBody MembershipPlanRequest request
    ) {
        MembershipPlanResponse plan = membershipPlanService.createMembershipPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Membership plan created successfully", plan));
    }

    @Operation(summary = "Get membership plans")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<MembershipPlanResponse>>> getAllMembershipPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership plans retrieved successfully",
                        membershipPlanService.getAllMembershipPlans(page, size, sortBy, direction, search))
        );
    }

    @Operation(summary = "Get membership plan by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> getMembershipPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership plan retrieved successfully",
                        membershipPlanService.getMembershipPlanById(id))
        );
    }

    @Operation(summary = "Update membership plan")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> updateMembershipPlan(
            @PathVariable Long id,
            @Valid @RequestBody MembershipPlanRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership plan updated successfully",
                        membershipPlanService.updateMembershipPlan(id, request))
        );
    }

    @Operation(summary = "Deactivate membership plan")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> deleteMembershipPlan(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership plan deactivated successfully",
                        membershipPlanService.deleteMembershipPlan(id))
        );
    }
}
