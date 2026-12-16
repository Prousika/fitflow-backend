package com.fitflow.member.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.member.dto.MemberProfileResponse;
import com.fitflow.member.dto.MemberRequest;
import com.fitflow.member.dto.MemberResponse;
import com.fitflow.member.service.MemberService;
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
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(
            @Valid @RequestBody MemberRequest request
    ) {
        MemberResponse member = memberService.createMember(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Member created successfully", member));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MemberResponse>>> getAllMembers() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Members retrieved successfully", memberService.getAllMembers())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member retrieved successfully", memberService.getMemberById(id))
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<MemberProfileResponse>> getMemberByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member profile retrieved successfully",
                        memberService.getMemberByUserId(userId))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody MemberRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member updated successfully", memberService.updateMember(id, request))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> deleteMember(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Member deactivated successfully", memberService.deleteMember(id))
        );
    }
}
