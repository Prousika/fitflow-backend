package com.fitflow.membership.service;

import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.entity.Member;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.membership.dto.MembershipRequest;
import com.fitflow.membership.dto.MembershipResponse;
import com.fitflow.membership.dto.MembershipSummaryResponse;
import com.fitflow.membership.entity.Membership;
import com.fitflow.membership.entity.Membership.MembershipStatus;
import com.fitflow.membership.mapper.MembershipMapper;
import com.fitflow.membership.repository.MembershipRepository;
import com.fitflow.membershipplan.entity.MembershipPlan;
import com.fitflow.membershipplan.repository.MembershipPlanRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final MembershipMapper membershipMapper;

    public MembershipResponse createMembership(MembershipRequest request) {
        validateDates(request);
        MembershipStatus status = effectiveStatus(request);
        validateActiveMembership(request.getMemberId(), status, null);

        Member member = findActiveMemberById(request.getMemberId());
        MembershipPlan plan = findActivePlanById(request.getPlanId());
        Membership membership = membershipMapper.toEntity(request, member, plan);
        return membershipMapper.toResponse(membershipRepository.save(membership));
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> getAllMemberships() {
        return membershipRepository.findAll().stream()
                .map(membershipMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MembershipResponse getMembershipById(Long id) {
        return membershipMapper.toResponse(findMembershipById(id));
    }

    @Transactional(readOnly = true)
    public List<MembershipSummaryResponse> getMembershipsByMemberId(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        return membershipRepository.findByMember_Id(memberId).stream()
                .map(membershipMapper::toSummaryResponse)
                .toList();
    }

    public MembershipResponse updateMembership(Long id, MembershipRequest request) {
        validateDates(request);
        Membership membership = findMembershipById(id);
        MembershipStatus status = effectiveStatus(request);
        validateActiveMembership(request.getMemberId(), status, id);

        Member member = findActiveMemberById(request.getMemberId());
        MembershipPlan plan = findActivePlanById(request.getPlanId());
        membershipMapper.updateEntity(request, membership, member, plan);
        return membershipMapper.toResponse(membershipRepository.save(membership));
    }

    public MembershipResponse cancelMembership(Long id) {
        Membership membership = findMembershipById(id);
        if (membership.getStatus() != MembershipStatus.CANCELLED) {
            membership.setStatus(MembershipStatus.CANCELLED);
            membershipRepository.save(membership);
        }
        return membershipMapper.toResponse(membership);
    }

    private Membership findMembershipById(Long id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + id));
    }

    private Member findActiveMemberById(Long id) {
        return memberRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active member not found with id: " + id));
    }

    private MembershipPlan findActivePlanById(Long id) {
        return membershipPlanRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active membership plan not found with id: " + id));
    }

    private MembershipStatus effectiveStatus(MembershipRequest request) {
        return request.getStatus() == null ? MembershipStatus.ACTIVE : request.getStatus();
    }

    private void validateDates(MembershipRequest request) {
        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Membership start date cannot be after its end date");
        }
    }

    private void validateActiveMembership(Long memberId, MembershipStatus status, Long membershipId) {
        if (status != MembershipStatus.ACTIVE) {
            return;
        }

        boolean alreadyHasActiveMembership = membershipId == null
                ? membershipRepository.existsByMember_IdAndStatus(memberId, MembershipStatus.ACTIVE)
                : membershipRepository.existsByMember_IdAndStatusAndIdNot(
                        memberId,
                        MembershipStatus.ACTIVE,
                        membershipId
                );
        if (alreadyHasActiveMembership) {
            throw new BadRequestException("The member already has an active membership");
        }
    }
}
