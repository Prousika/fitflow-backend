package com.fitflow.membershipplan.repository;

import com.fitflow.membershipplan.entity.MembershipPlan;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    boolean existsByPlanName(String planName);

    boolean existsByPlanNameAndIdNot(String planName, Long id);

    List<MembershipPlan> findByIsActiveTrue();

    List<MembershipPlan> findByDurationDays(Integer durationDays);

    List<MembershipPlan> findByPriceBetween(BigDecimal minimumPrice, BigDecimal maximumPrice);

    Optional<MembershipPlan> findByIdAndIsActiveTrue(Long id);
}
