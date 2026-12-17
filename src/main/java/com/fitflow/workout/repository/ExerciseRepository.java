package com.fitflow.workout.repository;

import com.fitflow.workout.entity.Exercise;
import com.fitflow.workout.enums.MuscleGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    Optional<Exercise> findByExerciseName(String exerciseName);

    List<Exercise> findByMuscleGroup(MuscleGroup muscleGroup);

    boolean existsByExerciseName(String exerciseName);

    boolean existsByExerciseNameAndIdNot(String exerciseName, Long id);

    List<Exercise> findByIsActiveTrue();

    Optional<Exercise> findByIdAndIsActiveTrue(Long id);

    @Query("""
            select e from Exercise e
            where e.isActive = true
                and (:search is null or lower(e.exerciseName) like lower(concat('%', :search, '%')))
            """)
    Page<Exercise> searchActive(@Param("search") String search, Pageable pageable);
}
