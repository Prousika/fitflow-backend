package com.fitflow.nutrition.service;

import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.nutrition.dto.NutritionMealRequest;
import com.fitflow.nutrition.dto.NutritionMealResponse;
import com.fitflow.nutrition.entity.NutritionMeal;
import com.fitflow.nutrition.entity.NutritionPlan;
import com.fitflow.nutrition.mapper.NutritionMealMapper;
import com.fitflow.nutrition.repository.NutritionMealRepository;
import com.fitflow.nutrition.repository.NutritionPlanRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NutritionMealService {

    private final NutritionMealRepository nutritionMealRepository;
    private final NutritionPlanRepository nutritionPlanRepository;
    private final NutritionMealMapper nutritionMealMapper;

    public NutritionMealResponse createNutritionMeal(NutritionMealRequest request) {
        NutritionPlan plan = findActiveNutritionPlanById(request.getPlanId());
        NutritionMeal meal = nutritionMealMapper.toEntity(request, plan);
        return nutritionMealMapper.toResponse(nutritionMealRepository.save(meal));
    }

    @Transactional(readOnly = true)
    public List<NutritionMealResponse> getAllNutritionMeals() {
        return nutritionMealRepository.findAll().stream()
                .map(nutritionMealMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NutritionMealResponse getNutritionMealById(Long id) {
        return nutritionMealMapper.toResponse(findNutritionMealById(id));
    }

    @Transactional(readOnly = true)
    public List<NutritionMealResponse> getNutritionMealsByPlanId(Long planId) {
        if (!nutritionPlanRepository.existsById(planId)) {
            throw new ResourceNotFoundException("Nutrition plan not found with id: " + planId);
        }
        return nutritionMealRepository.findByPlan_IdOrderByIdAsc(planId).stream()
                .map(nutritionMealMapper::toResponse)
                .toList();
    }

    public NutritionMealResponse updateNutritionMeal(Long id, NutritionMealRequest request) {
        NutritionMeal meal = findNutritionMealById(id);
        NutritionPlan plan = findActiveNutritionPlanById(request.getPlanId());
        nutritionMealMapper.updateEntity(request, meal, plan);
        return nutritionMealMapper.toResponse(nutritionMealRepository.save(meal));
    }

    public NutritionMealResponse deleteNutritionMeal(Long id) {
        NutritionMeal meal = findNutritionMealById(id);
        NutritionMealResponse response = nutritionMealMapper.toResponse(meal);
        nutritionMealRepository.delete(meal);
        return response;
    }

    private NutritionMeal findNutritionMealById(Long id) {
        return nutritionMealRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nutrition meal not found with id: " + id));
    }

    private NutritionPlan findActiveNutritionPlanById(Long id) {
        return nutritionPlanRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active nutrition plan not found with id: " + id));
    }
}
