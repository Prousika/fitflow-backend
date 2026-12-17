package com.fitflow.user.service;

import com.fitflow.common.enums.UserStatus;
import com.fitflow.common.enums.Role;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.user.dto.UserRequest;
import com.fitflow.user.dto.UserResponse;
import com.fitflow.user.entity.User;
import com.fitflow.user.mapper.UserMapper;
import com.fitflow.user.repository.UserRepository;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    /**
     * Creates a user account after checking that its email is unused.
     */
    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with this email already exists");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return userMapper.toResponse(userRepository.save(user));
    }

    /**
     * Retrieves a user by its identifier.
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserById(id));
    }

    /**
     * Retrieves a user by its email address.
     *
     * @param email the user's email address
     * @return the matching user
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }

    /**
     * Retrieves all user accounts.
     *
     * @return all users
     */
    @Transactional(readOnly = true)
    public PaginationResponse<UserResponse> getAllUsers(
            int page, int size, String sortBy, String direction, String search, Role role, UserStatus status
    ) {
        Page<User> users = userRepository.search(
                PaginationSupport.normalizeSearch(search),
                role,
                status,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "email", "role", "status", "createdAt", "updatedAt"))
        );
        return PaginationResponse.from(users.map(userMapper::toResponse), sortBy, direction);
    }

    /**
     * Replaces a user's profile and password with the supplied details.
     *
     * @param id the user identifier
     * @param request the new user details
     * @return the updated user
     */
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = findUserById(id);
        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with this email already exists");
        }

        userMapper.updateEntity(request, user);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return userMapper.toResponse(userRepository.save(user));
    }

    /**
     * Disables a user account without deleting its record.
     *
     * @param id the user identifier
     * @return the disabled user
     */
    public UserResponse disableUser(Long id) {
        User user = findUserById(id);
        user.setStatus(UserStatus.INACTIVE);
        return userMapper.toResponse(userRepository.save(user));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
