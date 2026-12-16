package com.fitflow.nutrition.repository;

import com.fitflow.nutrition.entity.NutritionPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NutritionPlanRepository extends JpaRepository<NutritionPlan, Long> {

    List<NutritionPlan> findByTrainer_Id(Long trainerId);

    List<NutritionPlan> findByNameContainingIgnoreCase(String name);

    boolean existsByTrainer_IdAndNameIgnoreCase(Long trainerId, String name);

    boolean existsByTrainer_IdAndNameIgnoreCaseAndIdNot(Long trainerId, String name, Long id);

    List<NutritionPlan> findByIsActiveTrue();

    Optional<NutritionPlan> findByIdAndIsActiveTrue(Long id);
}
