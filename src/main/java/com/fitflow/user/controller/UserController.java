package com.fitflow.user.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.enums.Role;
import com.fitflow.common.enums.UserStatus;
import com.fitflow.user.dto.UserRequest;
import com.fitflow.user.dto.UserResponse;
import com.fitflow.user.service.UserService;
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
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Manage user accounts, roles, and account status")

public class UserController {

    private final UserService userService;

    @Operation(summary = "Create user")
    
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserRequest request) {
        UserResponse user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "User created successfully", user));
    }

    @Operation(summary = "Get all users")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Users retrieved successfully",
                        userService.getAllUsers(page, size, sortBy, direction, search, role, status))
        );
    }

    @Operation(summary = "Get user by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "User retrieved successfully", userService.getUserById(id))
        );
    }
    @Operation(summary = "Update user")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "User updated successfully", userService.updateUser(id, request))
        );
    }

    @Operation(summary = "Disable user")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> disableUser(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "User disabled successfully", userService.disableUser(id))
        );
    }
}
