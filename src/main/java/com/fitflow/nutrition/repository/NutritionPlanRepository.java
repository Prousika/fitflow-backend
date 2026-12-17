package com.fitflow.nutrition.repository;

import com.fitflow.nutrition.entity.NutritionPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NutritionPlanRepository extends JpaRepository<NutritionPlan, Long> {

    List<NutritionPlan> findByTrainer_Id(Long trainerId);

    List<NutritionPlan> findByNameContainingIgnoreCase(String name);

    boolean existsByTrainer_IdAndNameIgnoreCase(Long trainerId, String name);

    boolean existsByTrainer_IdAndNameIgnoreCaseAndIdNot(Long trainerId, String name, Long id);

    List<NutritionPlan> findByIsActiveTrue();

    Optional<NutritionPlan> findByIdAndIsActiveTrue(Long id);

    @Query("""
            select n from NutritionPlan n
            where n.isActive = true
                and (:trainerId is null or n.trainer.id = :trainerId)
                and (:search is null or lower(n.name) like lower(concat('%', :search, '%')))
            """)
    Page<NutritionPlan> searchActive(
            @Param("search") String search,
            @Param("trainerId") Long trainerId,
            Pageable pageable
    );
}
