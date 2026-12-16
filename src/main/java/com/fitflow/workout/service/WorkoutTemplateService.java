package com.fitflow.workout.service;

import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.repository.TrainerRepository;
import com.fitflow.workout.dto.WorkoutTemplateRequest;
import com.fitflow.workout.dto.WorkoutTemplateResponse;
import com.fitflow.workout.dto.WorkoutTemplateSummaryResponse;
import com.fitflow.workout.entity.WorkoutTemplate;
import com.fitflow.workout.mapper.WorkoutTemplateMapper;
import com.fitflow.workout.repository.WorkoutTemplateRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkoutTemplateService {

    private final WorkoutTemplateRepository workoutTemplateRepository;
    private final TrainerRepository trainerRepository;
    private final WorkoutTemplateMapper workoutTemplateMapper;

    public WorkoutTemplateResponse createWorkoutTemplate(WorkoutTemplateRequest request) {
        String name = request.getName().trim();
        if (workoutTemplateRepository.existsByTrainer_IdAndNameIgnoreCase(request.getTrainerId(), name)) {
            throw new DuplicateResourceException("This trainer already has a template with this name");
        }

        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        WorkoutTemplate template = workoutTemplateMapper.toEntity(request, trainer);
        return workoutTemplateMapper.toResponse(workoutTemplateRepository.save(template));
    }

    @Transactional(readOnly = true)
    public List<WorkoutTemplateSummaryResponse> getAllWorkoutTemplates() {
        return workoutTemplateRepository.findByIsActiveTrue().stream()
                .map(workoutTemplateMapper::toSummaryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkoutTemplateResponse getWorkoutTemplateById(Long id) {
        return workoutTemplateMapper.toResponse(findActiveTemplateById(id));
    }

    public WorkoutTemplateResponse updateWorkoutTemplate(Long id, WorkoutTemplateRequest request) {
        WorkoutTemplate template = findActiveTemplateById(id);
        String name = request.getName().trim();
        if (workoutTemplateRepository.existsByTrainer_IdAndNameIgnoreCaseAndIdNot(
                request.getTrainerId(), name, id)) {
            throw new DuplicateResourceException("This trainer already has a template with this name");
        }

        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        workoutTemplateMapper.updateEntity(request, template, trainer);
        return workoutTemplateMapper.toResponse(workoutTemplateRepository.save(template));
    }

    public WorkoutTemplateResponse deleteWorkoutTemplate(Long id) {
        WorkoutTemplate template = findActiveTemplateById(id);
        template.setIsActive(false);
        return workoutTemplateMapper.toResponse(workoutTemplateRepository.save(template));
    }

    private WorkoutTemplate findActiveTemplateById(Long id) {
        return workoutTemplateRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout template not found with id: " + id));
    }

    private Trainer findActiveTrainerById(Long id) {
        return trainerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active trainer not found with id: " + id));
    }
}
