package com.fitflow.trainer.dto;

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
public class TrainerResponse {

    private Long id;
    private Long userId;
    private String name;
    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private String phone;
    private BigDecimal salary;
    private LocalDate joiningDate;
    private Boolean active;
}
