package com.fitflow.workout.repository;

import com.fitflow.workout.entity.AssignedWorkout;
import com.fitflow.workout.entity.AssignedWorkout.AssignedWorkoutStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssignedWorkoutRepository extends JpaRepository<AssignedWorkout, Long> {

    @Query("select aw from AssignedWorkout aw where aw.member.id = :memberId")
    List<AssignedWorkout> findByMemberId(@Param("memberId") Long memberId);

    @Query("select aw from AssignedWorkout aw where aw.trainer.id = :trainerId")
    List<AssignedWorkout> findByTrainerId(@Param("trainerId") Long trainerId);

    @Query("select aw from AssignedWorkout aw where aw.template.id = :templateId")
    List<AssignedWorkout> findByWorkoutTemplateId(@Param("templateId") Long templateId);

    List<AssignedWorkout> findByStatus(AssignedWorkoutStatus status);

    default List<AssignedWorkout> findActiveAssignments() {
        return findByStatus(AssignedWorkoutStatus.ACTIVE);
    }

    List<AssignedWorkout> findByMember_Id(Long memberId);

    List<AssignedWorkout> findByTrainer_Id(Long trainerId);

    List<AssignedWorkout> findAllByOrderByIdAsc();

    Page<AssignedWorkout> findByMember_Id(Long memberId, Pageable pageable);

    Page<AssignedWorkout> findByStatus(AssignedWorkoutStatus status, Pageable pageable);

    Page<AssignedWorkout> findByMember_IdAndStatus(
            Long memberId,
            AssignedWorkoutStatus status,
            Pageable pageable
    );

    boolean existsByMember_IdAndTemplate_IdAndStatus(
            Long memberId,
            Long templateId,
            AssignedWorkoutStatus status
    );

    boolean existsByMember_IdAndTemplate_IdAndStatusAndIdNot(
            Long memberId,
            Long templateId,
            AssignedWorkoutStatus status,
            Long id
    );

}
