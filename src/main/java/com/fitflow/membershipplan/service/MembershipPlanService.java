package com.fitflow.membershipplan.service;

import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.membershipplan.dto.MembershipPlanRequest;
import com.fitflow.membershipplan.dto.MembershipPlanResponse;
import com.fitflow.membershipplan.entity.MembershipPlan;
import com.fitflow.membershipplan.mapper.MembershipPlanMapper;
import com.fitflow.membershipplan.repository.MembershipPlanRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final MembershipPlanMapper membershipPlanMapper;

    public MembershipPlanResponse createMembershipPlan(MembershipPlanRequest request) {
        String planName = request.getPlanName().trim();
        if (membershipPlanRepository.existsByPlanName(planName)) {
            throw new BadRequestException("A membership plan with this name already exists");
        }

        MembershipPlan plan = membershipPlanMapper.toEntity(request);
        return membershipPlanMapper.toResponse(membershipPlanRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<MembershipPlanResponse> getAllMembershipPlans() {
        return membershipPlanRepository.findByIsActiveTrue().stream()
                .map(membershipPlanMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MembershipPlanResponse getMembershipPlanById(Long id) {
        return membershipPlanMapper.toResponse(findActivePlanById(id));
    }

    public MembershipPlanResponse updateMembershipPlan(Long id, MembershipPlanRequest request) {
        MembershipPlan plan = findActivePlanById(id);
        String planName = request.getPlanName().trim();
        if (membershipPlanRepository.existsByPlanNameAndIdNot(planName, id)) {
            throw new BadRequestException("A membership plan with this name already exists");
        }

        membershipPlanMapper.updateEntity(request, plan);
        return membershipPlanMapper.toResponse(membershipPlanRepository.save(plan));
    }

    public MembershipPlanResponse deleteMembershipPlan(Long id) {
        MembershipPlan plan = findActivePlanById(id);
        plan.setIsActive(false);
        return membershipPlanMapper.toResponse(membershipPlanRepository.save(plan));
    }

    private MembershipPlan findActivePlanById(Long id) {
        return membershipPlanRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membership plan not found with id: " + id));
    }
}
