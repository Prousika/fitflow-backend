package com.fitflow.workout.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.entity.Member;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.repository.TrainerRepository;
import com.fitflow.workout.dto.AssignedWorkoutRequest;
import com.fitflow.workout.dto.AssignedWorkoutResponse;
import com.fitflow.workout.dto.AssignedWorkoutSummaryResponse;
import com.fitflow.workout.entity.AssignedWorkout;
import com.fitflow.workout.entity.AssignedWorkout.AssignedWorkoutStatus;
import com.fitflow.workout.entity.WorkoutTemplate;
import com.fitflow.workout.mapper.AssignedWorkoutMapper;
import com.fitflow.workout.repository.AssignedWorkoutRepository;
import com.fitflow.workout.repository.WorkoutTemplateRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignedWorkoutService {

    private final AssignedWorkoutRepository assignedWorkoutRepository;
    private final MemberRepository memberRepository;
    private final WorkoutTemplateRepository workoutTemplateRepository;
    private final TrainerRepository trainerRepository;
    private final AssignedWorkoutMapper assignedWorkoutMapper;

    public AssignedWorkoutResponse assignWorkout(AssignedWorkoutRequest request) {
        validateDates(request);
        AssignedWorkoutStatus status = effectiveStatus(request);
        validateDuplicateAssignment(request.getMemberId(), request.getTemplateId(), status, null);

        Member member = findActiveMemberById(request.getMemberId());
        WorkoutTemplate template = findActiveTemplateById(request.getTemplateId());
        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        AssignedWorkout assignment = assignedWorkoutMapper.toEntity(request, template, member, trainer);
        return assignedWorkoutMapper.toResponse(assignedWorkoutRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<AssignedWorkoutSummaryResponse> getAllAssignedWorkouts(
            int page, int size, String sortBy, String direction,
            Long memberId, AssignedWorkoutStatus status
    ) {
        Pageable pageable = PaginationSupport.pageable(
                page, size, sortBy, direction,
                Set.of("id", "startDate", "endDate", "status", "createdAt"));
        Page<AssignedWorkout> assignments;
        if (memberId != null && status != null) {
            assignments = assignedWorkoutRepository.findByMember_IdAndStatus(memberId, status, pageable);
        } else if (memberId != null) {
            assignments = assignedWorkoutRepository.findByMember_Id(memberId, pageable);
        } else if (status != null) {
            assignments = assignedWorkoutRepository.findByStatus(status, pageable);
        } else {
            assignments = assignedWorkoutRepository.findAll(pageable);
        }
        return PaginationResponse.from(assignments.map(assignedWorkoutMapper::toSummaryResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public AssignedWorkoutResponse getAssignedWorkoutById(Long id) {
        return assignedWorkoutMapper.toResponse(findAssignedWorkoutById(id));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<AssignedWorkoutSummaryResponse> getAssignedWorkoutsByMember(
            Long memberId, int page, int size, String sortBy, String direction
    ) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        Page<AssignedWorkout> assignments = assignedWorkoutRepository.findByMember_Id(
                memberId,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "startDate", "endDate", "status", "createdAt"))
        );
        return PaginationResponse.from(assignments.map(assignedWorkoutMapper::toSummaryResponse), sortBy, direction);
    }

    public AssignedWorkoutResponse updateAssignedWorkout(Long id, AssignedWorkoutRequest request) {
        validateDates(request);
        AssignedWorkout assignment = findAssignedWorkoutById(id);
        AssignedWorkoutStatus status = effectiveStatus(request);
        validateDuplicateAssignment(request.getMemberId(), request.getTemplateId(), status, id);

        Member member = findActiveMemberById(request.getMemberId());
        WorkoutTemplate template = findActiveTemplateById(request.getTemplateId());
        Trainer trainer = findActiveTrainerById(request.getTrainerId());
        assignedWorkoutMapper.updateEntity(request, assignment, template, member, trainer);
        return assignedWorkoutMapper.toResponse(assignedWorkoutRepository.save(assignment));
    }

    public AssignedWorkoutResponse completeAssignedWorkout(Long id) {
        AssignedWorkout assignment = findAssignedWorkoutById(id);
        if (assignment.getStatus() == AssignedWorkoutStatus.CANCELLED) {
            throw new BadRequestException("A cancelled workout assignment cannot be completed");
        }
        assignment.setStatus(AssignedWorkoutStatus.COMPLETED);
        return assignedWorkoutMapper.toResponse(assignedWorkoutRepository.save(assignment));
    }

    public AssignedWorkoutResponse deleteAssignedWorkout(Long id) {
        AssignedWorkout assignment = findAssignedWorkoutById(id);
        AssignedWorkoutResponse response = assignedWorkoutMapper.toResponse(assignment);
        assignedWorkoutRepository.delete(assignment);
        return response;
    }

    private AssignedWorkout findAssignedWorkoutById(Long id) {
        return assignedWorkoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assigned workout not found with id: " + id));
    }

    private Member findActiveMemberById(Long id) {
        return memberRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active member not found with id: " + id));
    }

    private WorkoutTemplate findActiveTemplateById(Long id) {
        return workoutTemplateRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active workout template not found with id: " + id));
    }

    private Trainer findActiveTrainerById(Long id) {
        return trainerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active trainer not found with id: " + id));
    }

    private AssignedWorkoutStatus effectiveStatus(AssignedWorkoutRequest request) {
        return request.getStatus() == null ? AssignedWorkoutStatus.ACTIVE : request.getStatus();
    }

    private void validateDates(AssignedWorkoutRequest request) {
        if (request.getStartDate() != null
                && request.getEndDate() != null
                && request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Workout assignment start date cannot be after its end date");
        }
    }

    private void validateDuplicateAssignment(
            Long memberId,
            Long templateId,
            AssignedWorkoutStatus status,
            Long assignmentId
    ) {
        if (status != AssignedWorkoutStatus.ACTIVE) {
            return;
        }

        boolean alreadyAssigned = assignmentId == null
                ? assignedWorkoutRepository.existsByMember_IdAndTemplate_IdAndStatus(
                        memberId, templateId, AssignedWorkoutStatus.ACTIVE)
                : assignedWorkoutRepository.existsByMember_IdAndTemplate_IdAndStatusAndIdNot(
                        memberId, templateId, AssignedWorkoutStatus.ACTIVE, assignmentId);
        if (alreadyAssigned) {
            throw new DuplicateResourceException("This workout is already actively assigned to the member");
        }
    }
}
