package com.fitflow.user.dto;

import com.fitflow.common.enums.Role;
import com.fitflow.common.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * User account details returned by user management endpoints.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private Role role;
    private UserStatus status;
}
