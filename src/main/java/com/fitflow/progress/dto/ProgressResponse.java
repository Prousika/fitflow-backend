package com.fitflow.progress.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressResponse {

    private Long id;
    private Long memberId;
    private Long trainerId;
    private BigDecimal weightKg;
    private BigDecimal bodyFatPercent;
    private BigDecimal muscleMassKg;
    private BigDecimal chestCm;
    private BigDecimal waistCm;
    private BigDecimal armsCm;
    private String photoUrl;
    private LocalDate recordedDate;
}
