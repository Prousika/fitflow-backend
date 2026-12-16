package com.fitflow.attendance.mapper;

import com.fitflow.attendance.dto.AttendanceRequest;
import com.fitflow.attendance.dto.AttendanceResponse;
import com.fitflow.attendance.entity.Attendance;
import com.fitflow.member.entity.Member;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

    public Attendance toEntity(AttendanceRequest request, Member member) {
        Attendance attendance = new Attendance();
        updateEntity(request, attendance, member);
        return attendance;
    }

    public void updateEntity(AttendanceRequest request, Attendance attendance, Member member) {
        attendance.setMember(member);
        attendance.setCheckIn(request.getCheckIn());
        attendance.setCheckOut(request.getCheckOut());
    }

    public AttendanceResponse toResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getMember().getId(),
                attendance.getCheckIn(),
                attendance.getCheckOut()
        );
    }
}
