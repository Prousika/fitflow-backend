package com.fitflow.membership.dto;

import com.fitflow.membership.entity.Membership.MembershipStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembershipRequest {

    @NotNull
    private Long memberId;

    @NotNull
    private Long planId;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    private MembershipStatus status = MembershipStatus.ACTIVE;
}
