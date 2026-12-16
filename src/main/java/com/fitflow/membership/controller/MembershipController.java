package com.fitflow.membership.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.membership.dto.MembershipRequest;
import com.fitflow.membership.dto.MembershipResponse;
import com.fitflow.membership.dto.MembershipSummaryResponse;
import com.fitflow.membership.service.MembershipService;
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
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;

    @PostMapping
    public ResponseEntity<ApiResponse<MembershipResponse>> createMembership(
            @Valid @RequestBody MembershipRequest request
    ) {
        MembershipResponse membership = membershipService.createMembership(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Membership created successfully", membership));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MembershipResponse>>> getAllMemberships() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Memberships retrieved successfully", membershipService.getAllMemberships())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipResponse>> getMembershipById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership retrieved successfully", membershipService.getMembershipById(id))
        );
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<ApiResponse<List<MembershipSummaryResponse>>> getMembershipsByMemberId(
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member memberships retrieved successfully",
                        membershipService.getMembershipsByMemberId(memberId))
        );
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipResponse>> deleteMembership(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership cancelled successfully",
                        membershipService.cancelMembership(id))
        );
    }
}
