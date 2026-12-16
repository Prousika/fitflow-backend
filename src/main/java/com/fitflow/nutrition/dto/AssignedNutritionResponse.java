package com.fitflow.nutrition.dto;

import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignedNutritionResponse {

    private Long id;
    private Long planId;
    private Long memberId;
    private Long trainerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private AssignedNutritionStatus status;
    private LocalDateTime createdAt;
}
