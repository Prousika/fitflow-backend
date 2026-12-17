package com.fitflow.user.repository;

import com.fitflow.common.enums.Role;
import com.fitflow.common.enums.UserStatus;
import com.fitflow.user.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Persistence operations for user accounts.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    @Query("""
            select u from User u
            where (:search is null or lower(u.email) like lower(concat('%', :search, '%')))
                and (:role is null or u.role = :role)
                and (:status is null or u.status = :status)
            """)
    Page<User> search(
            @Param("search") String search,
            @Param("role") Role role,
            @Param("status") UserStatus status,
            Pageable pageable
    );
}
