package com.fitflow.membership.mapper;

import com.fitflow.member.entity.Member;
import com.fitflow.membership.dto.MembershipRequest;
import com.fitflow.membership.dto.MembershipResponse;
import com.fitflow.membership.dto.MembershipSummaryResponse;
import com.fitflow.membership.entity.Membership;
import com.fitflow.membership.entity.Membership.MembershipStatus;
import com.fitflow.membershipplan.entity.MembershipPlan;
import org.springframework.stereotype.Component;

@Component
public class MembershipMapper {

    public Membership toEntity(MembershipRequest request, Member member, MembershipPlan plan) {
        Membership membership = new Membership();
        updateEntity(request, membership, member, plan);
        return membership;
    }

    public void updateEntity(
            MembershipRequest request,
            Membership membership,
            Member member,
            MembershipPlan plan
    ) {
        membership.setMember(member);
        membership.setPlan(plan);
        membership.setStartDate(request.getStartDate());
        membership.setEndDate(request.getEndDate());
        membership.setStatus(request.getStatus() == null ? MembershipStatus.ACTIVE : request.getStatus());
    }

    public MembershipResponse toResponse(Membership membership) {
        return new MembershipResponse(
                membership.getId(),
                membership.getMember().getId(),
                membership.getPlan().getId(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }

    public MembershipSummaryResponse toSummaryResponse(Membership membership) {
        return new MembershipSummaryResponse(
                membership.getId(),
                membership.getPlan().getId(),
                membership.getStartDate(),
                membership.getEndDate(),
                membership.getStatus()
        );
    }
}
