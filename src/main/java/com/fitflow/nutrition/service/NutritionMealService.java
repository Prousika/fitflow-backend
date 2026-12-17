package com.fitflow.nutrition.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.nutrition.dto.NutritionMealRequest;
import com.fitflow.nutrition.dto.NutritionMealResponse;
import com.fitflow.nutrition.entity.NutritionMeal;
import com.fitflow.nutrition.entity.NutritionPlan;
import com.fitflow.nutrition.mapper.NutritionMealMapper;
import com.fitflow.nutrition.repository.NutritionMealRepository;
import com.fitflow.nutrition.repository.NutritionPlanRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
    public PaginationResponse<NutritionMealResponse> getAllNutritionMeals(
            int page, int size, String sortBy, String direction, Long planId, String search
    ) {
        Page<NutritionMeal> meals = nutritionMealRepository.search(
                planId,
                PaginationSupport.normalizeSearch(search),
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "mealType", "foodName", "quantity", "proteinGrams",
                                "carbsGrams", "fatGrams", "calories"))
        );
        return PaginationResponse.from(meals.map(nutritionMealMapper::toResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public NutritionMealResponse getNutritionMealById(Long id) {
        return nutritionMealMapper.toResponse(findNutritionMealById(id));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<NutritionMealResponse> getNutritionMealsByPlanId(
            Long planId, int page, int size, String sortBy, String direction, String search
    ) {
        if (!nutritionPlanRepository.existsById(planId)) {
            throw new ResourceNotFoundException("Nutrition plan not found with id: " + planId);
        }
        Page<NutritionMeal> meals = nutritionMealRepository.search(
                planId,
                PaginationSupport.normalizeSearch(search),
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "mealType", "foodName", "quantity", "proteinGrams",
                                "carbsGrams", "fatGrams", "calories"))
        );
        return PaginationResponse.from(meals.map(nutritionMealMapper::toResponse), sortBy, direction);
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
