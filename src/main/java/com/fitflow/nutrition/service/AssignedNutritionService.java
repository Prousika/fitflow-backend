package com.fitflow.nutrition.service;

import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.entity.Member;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.nutrition.dto.AssignedNutritionRequest;
import com.fitflow.nutrition.dto.AssignedNutritionResponse;
import com.fitflow.nutrition.entity.AssignedNutrition;
import com.fitflow.nutrition.entity.AssignedNutrition.AssignedNutritionStatus;
import com.fitflow.nutrition.entity.NutritionPlan;
import com.fitflow.nutrition.mapper.AssignedNutritionMapper;
import com.fitflow.nutrition.repository.AssignedNutritionRepository;
import com.fitflow.nutrition.repository.NutritionPlanRepository;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.repository.TrainerRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignedNutritionService {

    private final AssignedNutritionRepository assignedNutritionRepository;
    private final NutritionPlanRepository nutritionPlanRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final AssignedNutritionMapper assignedNutritionMapper;

    public AssignedNutritionResponse createAssignedNutrition(AssignedNutritionRequest request) {
        validateDates(request);
        NutritionPlan plan = findActivePlanById(request.getPlanId());
        Member member = findActiveMemberById(request.getMemberId());
        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        AssignedNutrition assignedNutrition = assignedNutritionMapper.toEntity(request, plan, member, trainer);
        return assignedNutritionMapper.toResponse(assignedNutritionRepository.save(assignedNutrition));
    }

    @Transactional(readOnly = true)
    public List<AssignedNutritionResponse> getAllAssignedNutrition() {
        return assignedNutritionRepository.findAll().stream()
                .map(assignedNutritionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssignedNutritionResponse getAssignedNutritionById(Long id) {
        return assignedNutritionMapper.toResponse(findAssignedNutritionById(id));
    }

    @Transactional(readOnly = true)
    public List<AssignedNutritionResponse> getAssignedNutritionByMemberId(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        return assignedNutritionRepository.findByMember_Id(memberId).stream()
                .map(assignedNutritionMapper::toResponse)
                .toList();
    }

    public AssignedNutritionResponse updateAssignedNutrition(Long id, AssignedNutritionRequest request) {
        validateDates(request);
        AssignedNutrition assignedNutrition = findAssignedNutritionById(id);
        NutritionPlan plan = findActivePlanById(request.getPlanId());
        Member member = findActiveMemberById(request.getMemberId());
        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        assignedNutritionMapper.updateEntity(request, assignedNutrition, plan, member, trainer);
        return assignedNutritionMapper.toResponse(assignedNutritionRepository.save(assignedNutrition));
    }

    public AssignedNutritionResponse deleteAssignedNutrition(Long id) {
        AssignedNutrition assignedNutrition = findAssignedNutritionById(id);
        AssignedNutritionResponse response = assignedNutritionMapper.toResponse(assignedNutrition);
        assignedNutritionRepository.delete(assignedNutrition);
        return response;
    }

    private AssignedNutrition findAssignedNutritionById(Long id) {
        return assignedNutritionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assigned nutrition not found with id: " + id));
    }

    private NutritionPlan findActivePlanById(Long id) {
        return nutritionPlanRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active nutrition plan not found with id: " + id));
    }

    private Member findActiveMemberById(Long id) {
        return memberRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active member not found with id: " + id));
    }

    private Trainer findActiveTrainerById(Long id) {
        return trainerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active trainer not found with id: " + id));
    }

    private void validateDates(AssignedNutritionRequest request) {
        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Nutrition assignment start date cannot be after its end date");
        }
    }
}
