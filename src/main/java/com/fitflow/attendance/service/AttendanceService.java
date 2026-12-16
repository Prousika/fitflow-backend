package com.fitflow.attendance.service;

import com.fitflow.attendance.dto.AttendanceRequest;
import com.fitflow.attendance.dto.AttendanceResponse;
import com.fitflow.attendance.entity.Attendance;
import com.fitflow.attendance.mapper.AttendanceMapper;
import com.fitflow.attendance.repository.AttendanceRepository;
import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.entity.Member;
import com.fitflow.member.repository.MemberRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;
    private final AttendanceMapper attendanceMapper;

    public AttendanceResponse createAttendance(AttendanceRequest request) {
        validateTimes(request.getCheckIn(), request.getCheckOut());
        Member member = findMemberById(request.getMemberId());
        if (request.getCheckOut() == null && attendanceRepository.existsByMember_IdAndCheckOutIsNull(member.getId())) {
            throw new BadRequestException("The member already has an active check-in");
        }

        Attendance attendance = attendanceMapper.toEntity(request, member);
        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAllAttendance() {
        return attendanceRepository.findAll().stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AttendanceResponse getAttendanceById(Long id) {
        return attendanceMapper.toResponse(findAttendanceById(id));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByMemberId(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        return attendanceRepository.findByMember_IdOrderByCheckInDesc(memberId).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    public AttendanceResponse updateAttendance(Long id, AttendanceRequest request) {
        Attendance attendance = findAttendanceById(id);
        validateTimes(request.getCheckIn(), request.getCheckOut());
        Member member = findMemberById(request.getMemberId());
        if (request.getCheckOut() == null
                && attendanceRepository.existsByMember_IdAndCheckOutIsNullAndIdNot(member.getId(), id)) {
            throw new BadRequestException("The member already has another active check-in");
        }

        attendanceMapper.updateEntity(request, attendance, member);
        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    public AttendanceResponse checkOut(Long id, LocalDateTime checkOut) {
        if (checkOut == null) {
            throw new BadRequestException("Check-out time is required");
        }
        Attendance attendance = findAttendanceById(id);
        if (attendance.getCheckOut() != null) {
            throw new BadRequestException("This attendance record has already been checked out");
        }
        validateTimes(attendance.getCheckIn(), checkOut);
        attendance.setCheckOut(checkOut);
        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    public AttendanceResponse deleteAttendance(Long id) {
        Attendance attendance = findAttendanceById(id);
        AttendanceResponse response = attendanceMapper.toResponse(attendance);
        attendanceRepository.delete(attendance);
        return response;
    }

    private Attendance findAttendanceById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with id: " + id));
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

    private void validateTimes(LocalDateTime checkIn, LocalDateTime checkOut) {
        if (checkIn == null) {
            throw new BadRequestException("Check-in time is required");
        }
        if (checkOut != null && !checkOut.isAfter(checkIn)) {
            throw new BadRequestException("Check-out time must be after check-in time");
        }
    }
}
