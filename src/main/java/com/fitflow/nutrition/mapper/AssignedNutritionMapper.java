package com.fitflow.nutrition.mapper;

import com.fitflow.member.entity.Member;
import com.fitflow.nutrition.dto.AssignedNutritionRequest;
import com.fitflow.nutrition.dto.AssignedNutritionResponse;
import com.fitflow.nutrition.entity.AssignedNutrition;
import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import com.fitflow.nutrition.entity.NutritionPlan;
import com.fitflow.trainer.entity.Trainer;
import org.springframework.stereotype.Component;

@Component
public class AssignedNutritionMapper {

    public AssignedNutrition toEntity(
            AssignedNutritionRequest request,
            NutritionPlan plan,
            Member member,
            Trainer trainer
    ) {
        AssignedNutrition assignedNutrition = new AssignedNutrition();
        updateEntity(request, assignedNutrition, plan, member, trainer);
        return assignedNutrition;
    }

    public void updateEntity(
            AssignedNutritionRequest request,
            AssignedNutrition assignedNutrition,
            NutritionPlan plan,
            Member member,
            Trainer trainer
    ) {
        assignedNutrition.setPlan(plan);
        assignedNutrition.setMember(member);
        assignedNutrition.setTrainer(trainer);
        assignedNutrition.setStartDate(request.getStartDate());
        assignedNutrition.setEndDate(request.getEndDate());
        assignedNutrition.setStatus(
                request.getStatus() == null ? AssignedNutritionStatus.ACTIVE : request.getStatus()
        );
    }

    public AssignedNutritionResponse toResponse(AssignedNutrition assignedNutrition) {
        return new AssignedNutritionResponse(
                assignedNutrition.getId(),
                assignedNutrition.getPlan().getId(),
                assignedNutrition.getMember().getId(),
                assignedNutrition.getTrainer().getId(),
                assignedNutrition.getStartDate(),
                assignedNutrition.getEndDate(),
                assignedNutrition.getStatus(),
                assignedNutrition.getCreatedAt()
        );
    }
}
