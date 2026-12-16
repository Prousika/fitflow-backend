package com.fitflow.workout.repository;

import com.fitflow.workout.entity.Exercise;
import com.fitflow.workout.enums.MuscleGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    Optional<Exercise> findByExerciseName(String exerciseName);

    List<Exercise> findByMuscleGroup(MuscleGroup muscleGroup);

    boolean existsByExerciseName(String exerciseName);

    boolean existsByExerciseNameAndIdNot(String exerciseName, Long id);

    List<Exercise> findByIsActiveTrue();

    Optional<Exercise> findByIdAndIsActiveTrue(Long id);
}
