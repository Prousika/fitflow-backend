package com.fitflow.workout.repository;

import com.fitflow.workout.entity.WorkoutTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkoutTemplateRepository extends JpaRepository<WorkoutTemplate, Long> {

    List<WorkoutTemplate> findByIsActiveTrue();

    List<WorkoutTemplate> findByTrainer_Id(Long trainerId);

    List<WorkoutTemplate> findByNameContainingIgnoreCase(String name);

    boolean existsByTrainer_IdAndNameIgnoreCase(Long trainerId, String name);

    boolean existsByTrainer_IdAndNameIgnoreCaseAndIdNot(Long trainerId, String name, Long id);

    Optional<WorkoutTemplate> findByIdAndIsActiveTrue(Long id);

    @Query("""
            select w from WorkoutTemplate w
            where w.isActive = true
                and (:trainerId is null or w.trainer.id = :trainerId)
                and (:search is null or lower(w.name) like lower(concat('%', :search, '%')))
            """)
    Page<WorkoutTemplate> searchActive(
            @Param("search") String search,
            @Param("trainerId") Long trainerId,
            Pageable pageable
    );
}
