package com.fitflow.membershipplan.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembershipPlanResponse {

    private Long id;
    private String planName;
    private Integer durationDays;
    private BigDecimal price;
    private String description;
    private Boolean isActive;
}
