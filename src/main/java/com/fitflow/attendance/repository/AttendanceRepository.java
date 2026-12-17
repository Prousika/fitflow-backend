package com.fitflow.attendance.repository;

import com.fitflow.attendance.entity.Attendance;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByMember_IdOrderByCheckInDesc(Long memberId);

    boolean existsByMember_IdAndCheckOutIsNull(Long memberId);

    boolean existsByMember_IdAndCheckOutIsNullAndIdNot(Long memberId, Long id);

    Page<Attendance> findByMember_Id(Long memberId, Pageable pageable);
}
