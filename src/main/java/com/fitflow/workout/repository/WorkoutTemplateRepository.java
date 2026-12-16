package com.fitflow.workout.repository;

import com.fitflow.workout.entity.WorkoutTemplate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutTemplateRepository extends JpaRepository<WorkoutTemplate, Long> {

    List<WorkoutTemplate> findByIsActiveTrue();

    List<WorkoutTemplate> findByTrainer_Id(Long trainerId);

    List<WorkoutTemplate> findByNameContainingIgnoreCase(String name);

    boolean existsByTrainer_IdAndNameIgnoreCase(Long trainerId, String name);

    boolean existsByTrainer_IdAndNameIgnoreCaseAndIdNot(Long trainerId, String name, Long id);

    Optional<WorkoutTemplate> findByIdAndIsActiveTrue(Long id);
}
