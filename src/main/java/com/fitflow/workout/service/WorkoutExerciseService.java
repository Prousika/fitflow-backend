package com.fitflow.workout.service;

import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.workout.dto.WorkoutExerciseRequest;
import com.fitflow.workout.dto.WorkoutExerciseResponse;
import com.fitflow.workout.dto.WorkoutExerciseSummaryResponse;
import com.fitflow.workout.entity.Exercise;
import com.fitflow.workout.entity.WorkoutExercise;
import com.fitflow.workout.entity.WorkoutTemplate;
import com.fitflow.workout.mapper.WorkoutExerciseMapper;
import com.fitflow.workout.repository.ExerciseRepository;
import com.fitflow.workout.repository.WorkoutExerciseRepository;
import com.fitflow.workout.repository.WorkoutTemplateRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkoutExerciseService {

    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutTemplateRepository workoutTemplateRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutExerciseMapper workoutExerciseMapper;

    public WorkoutExerciseResponse createWorkoutExercise(WorkoutExerciseRequest request) {
        WorkoutTemplate template = findActiveTemplateById(request.getTemplateId());
        Exercise exercise = findActiveExerciseById(request.getExerciseId());
        WorkoutExercise workoutExercise = workoutExerciseMapper.toEntity(request, template, exercise);
        return workoutExerciseMapper.toResponse(workoutExerciseRepository.save(workoutExercise));
    }

    @Transactional(readOnly = true)
    public List<WorkoutExerciseResponse> getAllWorkoutExercises() {
        return workoutExerciseRepository.findAll().stream()
                .map(workoutExerciseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkoutExerciseResponse getWorkoutExerciseById(Long id) {
        return workoutExerciseMapper.toResponse(findWorkoutExerciseById(id));
    }

    @Transactional(readOnly = true)
    public List<WorkoutExerciseSummaryResponse> getWorkoutExercisesByTemplateId(Long templateId) {
        if (!workoutTemplateRepository.existsById(templateId)) {
            throw new ResourceNotFoundException("Workout template not found with id: " + templateId);
        }
        return workoutExerciseRepository.findByTemplate_IdOrderByIdAsc(templateId).stream()
                .map(workoutExerciseMapper::toSummaryResponse)
                .toList();
    }

    public WorkoutExerciseResponse updateWorkoutExercise(Long id, WorkoutExerciseRequest request) {
        WorkoutExercise workoutExercise = findWorkoutExerciseById(id);
        WorkoutTemplate template = findActiveTemplateById(request.getTemplateId());
        Exercise exercise = findActiveExerciseById(request.getExerciseId());
        workoutExerciseMapper.updateEntity(request, workoutExercise, template, exercise);
        return workoutExerciseMapper.toResponse(workoutExerciseRepository.save(workoutExercise));
    }

    public WorkoutExerciseResponse deleteWorkoutExercise(Long id) {
        WorkoutExercise workoutExercise = findWorkoutExerciseById(id);
        WorkoutExerciseResponse response = workoutExerciseMapper.toResponse(workoutExercise);
        workoutExerciseRepository.delete(workoutExercise);
        return response;
    }

    private WorkoutExercise findWorkoutExerciseById(Long id) {
        return workoutExerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout exercise not found with id: " + id));
    }

    private WorkoutTemplate findActiveTemplateById(Long id) {
        return workoutTemplateRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active workout template not found with id: " + id));
    }

    private Exercise findActiveExerciseById(Long id) {
        return exerciseRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active exercise not found with id: " + id));
    }
}
