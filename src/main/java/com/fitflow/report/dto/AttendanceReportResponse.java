package com.fitflow.report.dto;

import com.fitflow.attendance.dto.AttendanceResponse;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceReportResponse {

    private long totalAttendance;
    private long activeCheckIns;
    private long attendanceToday;
    private LocalDate reportDate;
    private long dailyAttendanceCount;
    private Long memberId;
    private List<AttendanceResponse> memberAttendanceHistory;
}
