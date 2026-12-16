package com.fitflow.membershipplan.mapper;

import com.fitflow.membershipplan.dto.MembershipPlanRequest;
import com.fitflow.membershipplan.dto.MembershipPlanResponse;
import com.fitflow.membershipplan.entity.MembershipPlan;
import org.springframework.stereotype.Component;

@Component
public class MembershipPlanMapper {

    public MembershipPlan toEntity(MembershipPlanRequest request) {
        MembershipPlan plan = new MembershipPlan();
        updateEntity(request, plan);
        return plan;
    }

    public void updateEntity(MembershipPlanRequest request, MembershipPlan plan) {
        plan.setPlanName(request.getPlanName().trim());
        plan.setDurationDays(request.getDurationDays());
        plan.setPrice(request.getPrice());
        plan.setDescription(request.getDescription());
    }

    public MembershipPlanResponse toResponse(MembershipPlan plan) {
        return new MembershipPlanResponse(
                plan.getId(),
                plan.getPlanName(),
                plan.getDurationDays(),
                plan.getPrice(),
                plan.getDescription(),
                plan.getIsActive()
        );
    }
}
