package com.fitflow.trainer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
public class TrainerRequest {

    @NotNull
    private Long userId;

    @Size(max = 100)
    private String specialization;

    @Size(max = 150)
    private String qualification;

    @Min(0)
    private Integer experienceYears;

    @Size(max = 15)
    private String phone;

    @DecimalMin("0.0")
    private BigDecimal salary;

    @NotNull
    private LocalDate joiningDate;

    private Boolean active;
}
