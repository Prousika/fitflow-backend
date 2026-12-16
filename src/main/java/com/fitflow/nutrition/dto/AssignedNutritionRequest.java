package com.fitflow.nutrition.dto;

import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignedNutritionRequest {

    @NotNull
    private Long planId;

    @NotNull
    private Long memberId;

    @NotNull
    private Long trainerId;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    private AssignedNutritionStatus status = AssignedNutritionStatus.ACTIVE;
}
