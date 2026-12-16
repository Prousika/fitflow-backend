package com.fitflow.report.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardReportResponse {

    private long totalMembers;
    private long activeMembers;
    private long totalTrainers;
    private long activeMemberships;
    private long expiredMemberships;
    private BigDecimal totalRevenue;
    private long todaysAttendance;
}
