package com.fitflow.nutrition.service;

import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.nutrition.dto.NutritionPlanRequest;
import com.fitflow.nutrition.dto.NutritionPlanResponse;
import com.fitflow.nutrition.dto.NutritionPlanSummaryResponse;
import com.fitflow.nutrition.entity.NutritionPlan;
import com.fitflow.nutrition.mapper.NutritionPlanMapper;
import com.fitflow.nutrition.repository.NutritionPlanRepository;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.repository.TrainerRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NutritionPlanService {

    private final NutritionPlanRepository nutritionPlanRepository;
    private final TrainerRepository trainerRepository;
    private final NutritionPlanMapper nutritionPlanMapper;

    public NutritionPlanResponse createNutritionPlan(NutritionPlanRequest request) {
        String name = request.getName().trim();
        if (nutritionPlanRepository.existsByTrainer_IdAndNameIgnoreCase(request.getTrainerId(), name)) {
            throw new DuplicateResourceException("This trainer already has a nutrition plan with this name");
        }

        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        NutritionPlan plan = nutritionPlanMapper.toEntity(request, trainer);
        return nutritionPlanMapper.toResponse(nutritionPlanRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<NutritionPlanSummaryResponse> getAllNutritionPlans() {
        return nutritionPlanRepository.findByIsActiveTrue().stream()
                .map(nutritionPlanMapper::toSummaryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NutritionPlanResponse getNutritionPlanById(Long id) {
        return nutritionPlanMapper.toResponse(findActiveNutritionPlanById(id));
    }

    public NutritionPlanResponse updateNutritionPlan(Long id, NutritionPlanRequest request) {
        NutritionPlan plan = findActiveNutritionPlanById(id);
        String name = request.getName().trim();
        if (nutritionPlanRepository.existsByTrainer_IdAndNameIgnoreCaseAndIdNot(
                request.getTrainerId(), name, id)) {
            throw new DuplicateResourceException("This trainer already has a nutrition plan with this name");
        }

        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        nutritionPlanMapper.updateEntity(request, plan, trainer);
        return nutritionPlanMapper.toResponse(nutritionPlanRepository.save(plan));
    }

    public NutritionPlanResponse deleteNutritionPlan(Long id) {
        NutritionPlan plan = findActiveNutritionPlanById(id);
        plan.setIsActive(false);
        return nutritionPlanMapper.toResponse(nutritionPlanRepository.save(plan));
    }

    private NutritionPlan findActiveNutritionPlanById(Long id) {
        return nutritionPlanRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nutrition plan not found with id: " + id));
    }

    private Trainer findActiveTrainerById(Long id) {
        return trainerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active trainer not found with id: " + id));
    }
}
