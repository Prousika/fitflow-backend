package com.fitflow.membershipplan.repository;

import com.fitflow.membershipplan.entity.MembershipPlan;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    boolean existsByPlanName(String planName);

    boolean existsByPlanNameAndIdNot(String planName, Long id);

    List<MembershipPlan> findByIsActiveTrue();

    List<MembershipPlan> findByDurationDays(Integer durationDays);

    List<MembershipPlan> findByPriceBetween(BigDecimal minimumPrice, BigDecimal maximumPrice);

    Optional<MembershipPlan> findByIdAndIsActiveTrue(Long id);

    @Query("""
            select p from MembershipPlan p
            where p.isActive = true
                and (:search is null or lower(p.planName) like lower(concat('%', :search, '%')))
            """)
    Page<MembershipPlan> searchActive(@Param("search") String search, Pageable pageable);
}
