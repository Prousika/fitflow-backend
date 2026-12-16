package com.fitflow.user.entity;

import com.fitflow.common.entity.BaseEntity;
import com.fitflow.common.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a FitFlow user account.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 60)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private Boolean enabled = true;

    /**
     * Creates a user account with the supplied profile and credential data.
     *
     * @param fullName the user's full name
     * @param email the user's unique email address
     * @param password the encoded password
     * @param role the user's role
     * @param enabled whether the account is enabled
     */
    public User(String fullName, String email, String password, Role role, Boolean enabled) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }
}
