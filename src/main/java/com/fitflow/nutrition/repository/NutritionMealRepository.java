package com.fitflow.nutrition.repository;

import com.fitflow.nutrition.entity.NutritionMeal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NutritionMealRepository extends JpaRepository<NutritionMeal, Long> {

    List<NutritionMeal> findByPlan_IdOrderByIdAsc(Long planId);
}
