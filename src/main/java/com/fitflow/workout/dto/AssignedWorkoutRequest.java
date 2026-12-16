package com.fitflow.workout.dto;

import com.fitflow.workout.entity.AssignedWorkout.AssignedWorkoutStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignedWorkoutRequest {

    @NotNull
    private Long templateId;

    @NotNull
    private Long memberId;

    @NotNull
    private Long trainerId;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    private AssignedWorkoutStatus status = AssignedWorkoutStatus.ACTIVE;
}
