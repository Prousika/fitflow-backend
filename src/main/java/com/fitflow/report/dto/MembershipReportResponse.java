package com.fitflow.report.dto;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembershipReportResponse {

    private long activeMemberships;
    private long expiredMemberships;
    private long totalMemberships;
    private Map<String, Long> membershipStatistics;
}
