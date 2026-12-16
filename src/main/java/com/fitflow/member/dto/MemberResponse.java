package com.fitflow.member.dto;

import com.fitflow.common.enums.Gender;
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
public class MemberResponse {

    private Long id;
    private Long userId;
    private Long trainerId;
    private String name;
    private String phone;
    private Gender gender;
    private LocalDate dateOfBirth;
    private BigDecimal heightCm;
    private String emergencyContact;
    private Boolean isActive;
}
