package com.fitflow.nutrition.repository;

import com.fitflow.nutrition.entity.AssignedNutrition;
import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssignedNutritionRepository extends JpaRepository<AssignedNutrition, Long> {

    List<AssignedNutrition> findByMember_Id(Long memberId);

    List<AssignedNutrition> findByPlan_Id(Long planId);

    List<AssignedNutrition> findByTrainer_Id(Long trainerId);

    List<AssignedNutrition> findByStatus(AssignedNutritionStatus status);

    @Query("""
            select a from AssignedNutrition a
            where (:memberId is null or a.member.id = :memberId)
                and (:trainerId is null or a.trainer.id = :trainerId)
                and (:status is null or a.status = :status)
            """)
    Page<AssignedNutrition> search(
            @Param("memberId") Long memberId,
            @Param("trainerId") Long trainerId,
            @Param("status") AssignedNutritionStatus status,
            Pageable pageable
    );
}
