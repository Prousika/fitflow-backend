package com.fitflow.report.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.report.dto.AttendanceReportResponse;
import com.fitflow.report.dto.DashboardReportResponse;
import com.fitflow.report.dto.MembershipReportResponse;
import com.fitflow.report.dto.ProgressReportResponse;
import com.fitflow.report.dto.RevenueReportResponse;
import com.fitflow.report.service.ReportService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardReportResponse>> getDashboardReport() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Dashboard report retrieved successfully",
                        reportService.getDashboardReport())
        );
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<RevenueReportResponse>> getRevenueReport(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Revenue report retrieved successfully",
                        reportService.getRevenueReport(startDate, endDate))
        );
    }

    @GetMapping("/memberships")
    public ResponseEntity<ApiResponse<MembershipReportResponse>> getMembershipReport() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Membership report retrieved successfully",
                        reportService.getMembershipReport())
        );
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<AttendanceReportResponse>> getAttendanceReport(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) LocalDate date
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance report retrieved successfully",
                        reportService.getAttendanceReport(memberId, date))
        );
    }

    @GetMapping("/progress/{memberId}")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> getProgressReport(
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Progress report retrieved successfully",
                        reportService.getProgressReport(memberId))
        );
    }
}
