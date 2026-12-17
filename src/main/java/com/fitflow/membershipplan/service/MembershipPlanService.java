package com.fitflow.membershipplan.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.membershipplan.dto.MembershipPlanRequest;
import com.fitflow.membershipplan.dto.MembershipPlanResponse;
import com.fitflow.membershipplan.entity.MembershipPlan;
import com.fitflow.membershipplan.mapper.MembershipPlanMapper;
import com.fitflow.membershipplan.repository.MembershipPlanRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
            throw new DuplicateResourceException("A membership plan with this name already exists");
        }

        MembershipPlan plan = membershipPlanMapper.toEntity(request);
        return membershipPlanMapper.toResponse(membershipPlanRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<MembershipPlanResponse> getAllMembershipPlans(
            int page, int size, String sortBy, String direction, String search
    ) {
        Page<MembershipPlan> plans = membershipPlanRepository.searchActive(
                PaginationSupport.normalizeSearch(search),
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "planName", "durationDays", "price", "isActive", "createdAt", "updatedAt"))
        );
        return PaginationResponse.from(plans.map(membershipPlanMapper::toResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public MembershipPlanResponse getMembershipPlanById(Long id) {
        return membershipPlanMapper.toResponse(findActivePlanById(id));
    }

    public MembershipPlanResponse updateMembershipPlan(Long id, MembershipPlanRequest request) {
        MembershipPlan plan = findActivePlanById(id);
        String planName = request.getPlanName().trim();
        if (membershipPlanRepository.existsByPlanNameAndIdNot(planName, id)) {
            throw new DuplicateResourceException("A membership plan with this name already exists");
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
