package com.fitflow.member.mapper;

import com.fitflow.member.dto.MemberProfileResponse;
import com.fitflow.member.dto.MemberRequest;
import com.fitflow.member.dto.MemberResponse;
import com.fitflow.member.entity.Member;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {

    public Member toEntity(MemberRequest request, User user, Trainer trainer) {
        Member member = new Member();
        member.setUser(user);
        member.setTrainer(trainer);
        updateEntity(request, member);
        return member;
    }

    public void updateEntity(MemberRequest request, Member member, User user, Trainer trainer) {
        member.setUser(user);
        member.setTrainer(trainer);
        updateEntity(request, member);
    }

    private void updateEntity(MemberRequest request, Member member) {
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        member.setGender(request.getGender());
        member.setDateOfBirth(request.getDateOfBirth());
        member.setHeightCm(request.getHeightCm());
        member.setEmergencyContact(request.getEmergencyContact());
    }

    public MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getTrainer() == null ? null : member.getTrainer().getId(),
                member.getName(),
                member.getPhone(),
                member.getGender(),
                member.getDateOfBirth(),
                member.getHeightCm(),
                member.getEmergencyContact(),
                member.getIsActive()
        );
    }

    public MemberProfileResponse toProfileResponse(Member member) {
        return new MemberProfileResponse(
                member.getId(),
                member.getUser().getId(),
                member.getTrainer() == null ? null : member.getTrainer().getId(),
                member.getName(),
                member.getPhone(),
                member.getGender(),
                member.getDateOfBirth(),
                member.getHeightCm(),
                member.getEmergencyContact()
        );
    }
}
