package com.fitflow.nutrition.repository;

import com.fitflow.nutrition.entity.NutritionMeal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NutritionMealRepository extends JpaRepository<NutritionMeal, Long> {

    List<NutritionMeal> findByPlan_IdOrderByIdAsc(Long planId);

    Page<NutritionMeal> findByPlan_Id(Long planId, Pageable pageable);

    @Query("""
            select m from NutritionMeal m
            where (:planId is null or m.plan.id = :planId)
                and (:search is null or lower(m.foodName) like lower(concat('%', :search, '%')))
            """)
    Page<NutritionMeal> search(
            @Param("planId") Long planId,
            @Param("search") String search,
            Pageable pageable
    );
}
