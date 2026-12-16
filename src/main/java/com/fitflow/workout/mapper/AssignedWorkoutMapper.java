package com.fitflow.workout.mapper;

import com.fitflow.member.entity.Member;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.workout.dto.AssignedWorkoutRequest;
import com.fitflow.workout.dto.AssignedWorkoutResponse;
import com.fitflow.workout.dto.AssignedWorkoutSummaryResponse;
import com.fitflow.workout.entity.AssignedWorkout;
import com.fitflow.workout.entity.AssignedWorkout.AssignedWorkoutStatus;
import com.fitflow.workout.entity.WorkoutTemplate;
import org.springframework.stereotype.Component;

@Component
public class AssignedWorkoutMapper {

    public AssignedWorkout toEntity(
            AssignedWorkoutRequest request,
            WorkoutTemplate template,
            Member member,
            Trainer trainer
    ) {
        AssignedWorkout assignedWorkout = new AssignedWorkout();
        updateEntity(request, assignedWorkout, template, member, trainer);
        return assignedWorkout;
    }

    public void updateEntity(
            AssignedWorkoutRequest request,
            AssignedWorkout assignedWorkout,
            WorkoutTemplate template,
            Member member,
            Trainer trainer
    ) {
        assignedWorkout.setTemplate(template);
        assignedWorkout.setMember(member);
        assignedWorkout.setTrainer(trainer);
        assignedWorkout.setStartDate(request.getStartDate());
        assignedWorkout.setEndDate(request.getEndDate());
        assignedWorkout.setStatus(
                request.getStatus() == null ? AssignedWorkoutStatus.ACTIVE : request.getStatus()
        );
    }

    public AssignedWorkoutResponse toResponse(AssignedWorkout assignedWorkout) {
        return new AssignedWorkoutResponse(
                assignedWorkout.getId(),
                assignedWorkout.getTemplate().getId(),
                assignedWorkout.getMember().getId(),
                assignedWorkout.getTrainer().getId(),
                assignedWorkout.getStartDate(),
                assignedWorkout.getEndDate(),
                assignedWorkout.getStatus(),
                assignedWorkout.getCreatedAt()
        );
    }

    public AssignedWorkoutSummaryResponse toSummaryResponse(AssignedWorkout assignedWorkout) {
        return new AssignedWorkoutSummaryResponse(
                assignedWorkout.getId(),
                assignedWorkout.getTemplate().getId(),
                assignedWorkout.getStartDate(),
                assignedWorkout.getEndDate(),
                assignedWorkout.getStatus()
        );
    }
}
