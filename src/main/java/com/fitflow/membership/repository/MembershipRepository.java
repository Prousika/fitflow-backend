package com.fitflow.membership.repository;

import com.fitflow.membership.entity.Membership;
import com.fitflow.membership.entity.Membership.MembershipStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByMember_Id(Long memberId);

    List<Membership> findByPlan_Id(Long planId);

    List<Membership> findByStatus(MembershipStatus status);

    List<Membership> findByEndDateBefore(LocalDate endDate);

    boolean existsByMember_IdAndStatus(Long memberId, MembershipStatus status);

    boolean existsByMember_IdAndStatusAndIdNot(Long memberId, MembershipStatus status, Long id);

    @Query("""
            select m from Membership m
            where (:memberId is null or m.member.id = :memberId)
                and (:status is null or m.status = :status)
            """)
    Page<Membership> search(
            @Param("memberId") Long memberId,
            @Param("status") MembershipStatus status,
            Pageable pageable
    );

    Page<Membership> findByMember_Id(Long memberId, Pageable pageable);
}
