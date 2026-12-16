package com.fitflow.membership.repository;

import com.fitflow.membership.entity.Membership;
import com.fitflow.membership.entity.Membership.MembershipStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByMember_Id(Long memberId);

    List<Membership> findByPlan_Id(Long planId);

    List<Membership> findByStatus(MembershipStatus status);

    List<Membership> findByEndDateBefore(LocalDate endDate);

    boolean existsByMember_IdAndStatus(Long memberId, MembershipStatus status);

    boolean existsByMember_IdAndStatusAndIdNot(Long memberId, MembershipStatus status, Long id);
}
