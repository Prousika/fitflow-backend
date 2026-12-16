package com.fitflow.auth.dto;

import com.fitflow.common.enums.Role;
import com.fitflow.common.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private Long userId;
    private String email;
    private Role role;
    private UserStatus status;
}
