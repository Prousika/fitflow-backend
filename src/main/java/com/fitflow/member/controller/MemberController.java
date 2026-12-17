package com.fitflow.member.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.member.dto.MemberProfileResponse;
import com.fitflow.member.dto.MemberRequest;
import com.fitflow.member.dto.MemberResponse;
import com.fitflow.member.service.MemberService;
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
@RequestMapping("/api/members")
@RequiredArgsConstructor
@Tag(name = "Member Management", description = "Manage member records and member profiles")

public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "Create member")
    
    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(
            @Valid @RequestBody MemberRequest request
    ) {
        MemberResponse member = memberService.createMember(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Member created successfully", member));
    }

    @Operation(summary = "Get all members")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<MemberResponse>>> getAllMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long trainerId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Members retrieved successfully",
                        memberService.getAllMembers(page, size, sortBy, direction, search, trainerId))
        );
    }

    @Operation(summary = "Get member by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member retrieved successfully", memberService.getMemberById(id))
        );
    }

    @Operation(summary = "Get member by user ID")
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> getMemberByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member profile retrieved successfully",
                        memberService.getMemberByUserId(userId))
        );
    }

    @Operation(summary = "Update member")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody MemberRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member updated successfully", memberService.updateMember(id, request))
        );
    }

    @Operation(summary = "Deactivate member")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> deleteMember(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member deactivated successfully", memberService.deleteMember(id))
        );
    }
}
