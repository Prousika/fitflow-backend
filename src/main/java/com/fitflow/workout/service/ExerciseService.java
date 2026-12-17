package com.fitflow.workout.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.workout.dto.ExerciseRequest;
import com.fitflow.workout.dto.ExerciseResponse;
import com.fitflow.workout.dto.ExerciseSummaryResponse;
import com.fitflow.workout.entity.Exercise;
import com.fitflow.workout.mapper.ExerciseMapper;
import com.fitflow.workout.repository.ExerciseRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final ExerciseMapper exerciseMapper;

    public ExerciseResponse createExercise(ExerciseRequest request) {
        String exerciseName = request.getExerciseName().trim();
        if (exerciseRepository.existsByExerciseName(exerciseName)) {
            throw new DuplicateResourceException("An exercise with this name already exists");
        }

        return exerciseMapper.toResponse(exerciseRepository.save(exerciseMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<ExerciseSummaryResponse> getAllExercises(
            int page, int size, String sortBy, String direction, String search
    ) {
        Page<Exercise> exercises = exerciseRepository.searchActive(
                PaginationSupport.normalizeSearch(search),
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "exerciseName", "muscleGroup", "isActive"))
        );
        return PaginationResponse.from(exercises.map(exerciseMapper::toSummaryResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public ExerciseResponse getExerciseById(Long id) {
        return exerciseMapper.toResponse(findActiveExerciseById(id));
    }

    public ExerciseResponse updateExercise(Long id, ExerciseRequest request) {
        Exercise exercise = findActiveExerciseById(id);
        String exerciseName = request.getExerciseName().trim();
        if (exerciseRepository.existsByExerciseNameAndIdNot(exerciseName, id)) {
            throw new DuplicateResourceException("An exercise with this name already exists");
        }

        exerciseMapper.updateEntity(request, exercise);
        return exerciseMapper.toResponse(exerciseRepository.save(exercise));
    }

    public ExerciseResponse deleteExercise(Long id) {
        Exercise exercise = findActiveExerciseById(id);
        exercise.setIsActive(false);
        return exerciseMapper.toResponse(exerciseRepository.save(exercise));
    }

    private Exercise findActiveExerciseById(Long id) {
        return exerciseRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));
    }
}
