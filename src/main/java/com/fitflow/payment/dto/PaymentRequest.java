package com.fitflow.payment.dto;

import com.fitflow.payment.enums.PaymentMethod;
import com.fitflow.payment.enums.PaymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull
    private Long memberId;

    @NotNull
    private Long membershipId;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Digits(integer = 8, fraction = 2)
    private BigDecimal amount;

    @NotNull
    private PaymentMethod paymentMethod;

    private PaymentStatus status = PaymentStatus.SUCCESS;

    @Size(max = 100)
    private String transactionRef;

    @NotNull
    private LocalDateTime transactionDate;
}
