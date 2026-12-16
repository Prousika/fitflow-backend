package com.fitflow.nutrition.repository;

import com.fitflow.nutrition.entity.AssignedNutrition;
import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignedNutritionRepository extends JpaRepository<AssignedNutrition, Long> {

    List<AssignedNutrition> findByMember_Id(Long memberId);

    List<AssignedNutrition> findByPlan_Id(Long planId);

    List<AssignedNutrition> findByTrainer_Id(Long trainerId);

    List<AssignedNutrition> findByStatus(AssignedNutritionStatus status);
}
