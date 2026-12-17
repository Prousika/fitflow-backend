package com.fitflow.member.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.dto.MemberProfileResponse;
import com.fitflow.member.dto.MemberRequest;
import com.fitflow.member.dto.MemberResponse;
import com.fitflow.member.entity.Member;
import com.fitflow.member.mapper.MemberMapper;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.repository.TrainerRepository;
import com.fitflow.user.entity.User;
import com.fitflow.user.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final TrainerRepository trainerRepository;
    private final MemberMapper memberMapper;

    public MemberResponse createMember(MemberRequest request) {
        if (memberRepository.existsByUser_Id(request.getUserId())) {
            throw new DuplicateResourceException("A member profile already exists for this user");
        }
        validatePhone(request.getPhone(), null);

        User user = findUserById(request.getUserId());
        Trainer trainer = findTrainerById(request.getTrainerId());
        Member member = memberMapper.toEntity(request, user, trainer);
        return memberMapper.toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<MemberResponse> getAllMembers(
            int page, int size, String sortBy, String direction, String search, Long trainerId
    ) {
        Page<Member> members = memberRepository.searchActive(
                PaginationSupport.normalizeSearch(search),
                trainerId,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "name", "phone", "gender", "dateOfBirth", "heightCm",
                                "isActive", "createdAt", "updatedAt"))
        );
        return PaginationResponse.from(members.map(memberMapper::toResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        return memberMapper.toResponse(findActiveMemberById(id));
    }

    @Transactional(readOnly = true)
    public MemberProfileResponse getMemberByUserId(Long userId) {
        Member member = memberRepository.findByUser_IdAndIsActiveTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found for user id: " + userId));
        return memberMapper.toProfileResponse(member);
    }

    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = findActiveMemberById(id);
        if (memberRepository.existsByUser_IdAndIdNot(request.getUserId(), id)) {
            throw new DuplicateResourceException("A member profile already exists for this user");
        }
        validatePhone(request.getPhone(), id);

        User user = findUserById(request.getUserId());
        Trainer trainer = findTrainerById(request.getTrainerId());
        memberMapper.updateEntity(request, member, user, trainer);
        return memberMapper.toResponse(memberRepository.save(member));
    }

    public MemberResponse deleteMember(Long id) {
        Member member = findActiveMemberById(id);
        member.setIsActive(false);
        return memberMapper.toResponse(memberRepository.save(member));
    }

    private Member findActiveMemberById(Long id) {
        return memberRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Trainer findTrainerById(Long id) {
        if (id == null) {
            return null;
        }
        return trainerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found with id: " + id));
    }

    private void validatePhone(String phone, Long memberId) {
        if (phone == null || phone.isBlank()) {
            return;
        }

        boolean alreadyUsed = memberId == null
                ? memberRepository.existsByPhone(phone)
                : memberRepository.existsByPhoneAndIdNot(phone, memberId);
        if (alreadyUsed) {
            throw new DuplicateResourceException("A member with this phone number already exists");
        }
    }
}
