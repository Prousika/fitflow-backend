package com.fitflow.member.dto;

import com.fitflow.common.enums.Gender;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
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
public class MemberRequest {

    @NotNull
    private Long userId;

    private Long trainerId;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 15)
    private String phone;

    private Gender gender;

    @Past
    private LocalDate dateOfBirth;

    @DecimalMin("0.01")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal heightCm;

    @Size(max = 15)
    private String emergencyContact;
}
