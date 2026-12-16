package com.fitflow.workout.dto;

import com.fitflow.workout.entity.AssignedWorkout.AssignedWorkoutStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignedWorkoutResponse {

    private Long id;
    private Long templateId;
    private Long memberId;
    private Long trainerId;
    private LocalDate startDate;
    private LocalDate endDate;
    private AssignedWorkoutStatus status;
    private LocalDateTime createdAt;
}
