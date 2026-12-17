package com.fitflow.auth.controller;

import com.fitflow.auth.dto.LoginRequest;
import com.fitflow.auth.dto.LoginResponse;
import com.fitflow.auth.dto.RegisterRequest;
import com.fitflow.auth.dto.RegisterResponse;
import com.fitflow.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Public registration and sign-in operations")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register")
    
    @PostMapping("/register")
    public ResponseEntity<com.fitflow.common.dto.ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new com.fitflow.common.dto.ApiResponse<>(true, "Registration successful", response));
    }

    @Operation(summary = "Log in")
    
    @PostMapping("/login")
    public ResponseEntity<com.fitflow.common.dto.ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(
                new com.fitflow.common.dto.ApiResponse<>(true, "Login successful", authService.login(request))
        );
    }
}
