package com.fitflow.membership.dto;

import com.fitflow.membership.entity.Membership.MembershipStatus;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MembershipResponse {

    private Long id;
    private Long memberId;
    private Long planId;
    private LocalDate startDate;
    private LocalDate endDate;
    private MembershipStatus status;
}
