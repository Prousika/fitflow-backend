package com.fitflow.user.mapper;

import com.fitflow.user.dto.UserProfileResponse;
import com.fitflow.user.dto.UserRequest;
import com.fitflow.user.dto.UserResponse;
import com.fitflow.user.entity.User;
import org.springframework.stereotype.Component;

/**
 * Maps user entities to and from user DTOs.
 */
@Component
public class UserMapper {

    /**
     * Creates a user entity from request data.
     *
     * @param request the incoming user data
     * @return the new user entity
     */
    public User toEntity(UserRequest request) {
        User user = new User(
                request.getEmail(),
                request.getPassword(),
                request.getRole()
        );
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        return user;
    }

    /**
     * Copies editable request fields into an existing user entity.
     *
     * @param request the incoming user data
     * @param user the entity to update
     */
    public void updateEntity(UserRequest request, User user) {
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
    }

    /**
     * Creates a request-shaped representation without returning the stored password.
     *
     * @param user the user entity
     * @return the request representation with no password populated
     */
    public UserRequest toRequest(User user) {
        return new UserRequest(user.getEmail(), null, user.getRole(), user.getStatus());
    }

    /**
     * Creates the standard user response from an entity.
     *
     * @param user the user entity
     * @return the user response
     */
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }

    /**
     * Creates a profile response from an entity.
     *
     * @param user the user entity
     * @return the profile response
     */
    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(user.getId(), user.getEmail());
    }
}
