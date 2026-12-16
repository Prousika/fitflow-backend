package com.fitflow.progress.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class ProgressRequest {

    @NotNull
    private Long memberId;

    private Long trainerId;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 3, fraction = 2)
    private BigDecimal weightKg;

    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 3, fraction = 1)
    private BigDecimal bodyFatPercent;

    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 3, fraction = 2)
    private BigDecimal muscleMassKg;

    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 4, fraction = 1)
    private BigDecimal chestCm;

    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 4, fraction = 1)
    private BigDecimal waistCm;

    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 4, fraction = 1)
    private BigDecimal armsCm;

    @Size(max = 255)
    private String photoUrl;

    @NotNull
    private LocalDate recordedDate;
}
