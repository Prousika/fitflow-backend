package com.fitflow.membership.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.DuplicateResourceException;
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
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
    public PaginationResponse<MembershipResponse> getAllMemberships(
            int page, int size, String sortBy, String direction, Long memberId, MembershipStatus status
    ) {
        Page<Membership> memberships = membershipRepository.search(
                memberId,
                status,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "startDate", "endDate", "status", "createdAt", "updatedAt"))
        );
        return PaginationResponse.from(memberships.map(membershipMapper::toResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public MembershipResponse getMembershipById(Long id) {
        return membershipMapper.toResponse(findMembershipById(id));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<MembershipSummaryResponse> getMembershipsByMemberId(
            Long memberId, int page, int size, String sortBy, String direction
    ) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        Page<Membership> memberships = membershipRepository.findByMember_Id(
                memberId,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "startDate", "endDate", "status", "createdAt", "updatedAt"))
        );
        return PaginationResponse.from(memberships.map(membershipMapper::toSummaryResponse), sortBy, direction);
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
            throw new DuplicateResourceException("The member already has an active membership");
        }
    }
}
