package com.fitflow.workout.repository;

import com.fitflow.workout.entity.WorkoutExercise;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, Long> {

    List<WorkoutExercise> findByTemplate_IdOrderByIdAsc(Long templateId);

    List<WorkoutExercise> findByExercise_Id(Long exerciseId);

    int deleteByTemplate_Id(Long templateId);

    Page<WorkoutExercise> findByTemplate_Id(Long templateId, Pageable pageable);
}
