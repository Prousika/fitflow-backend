package com.fitflow.report.dto;

import com.fitflow.progress.dto.ProgressResponse;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressReportResponse {

    private Long memberId;
    private List<ProgressResponse> progressHistory;
    private ProgressResponse latestProgress;
    private List<WeightTrendResponse> weightTrend;
}
