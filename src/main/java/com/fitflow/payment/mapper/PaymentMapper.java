package com.fitflow.payment.mapper;

import com.fitflow.member.entity.Member;
import com.fitflow.membership.entity.Membership;
import com.fitflow.payment.dto.PaymentRequest;
import com.fitflow.payment.dto.PaymentResponse;
import com.fitflow.payment.dto.PaymentSummaryResponse;
import com.fitflow.payment.entity.Payment;
import com.fitflow.payment.enums.PaymentStatus;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toEntity(PaymentRequest request, Member member, Membership membership) {
        Payment payment = new Payment();
        updateEntity(request, payment, member, membership);
        return payment;
    }

    public void updateEntity(PaymentRequest request, Payment payment, Member member, Membership membership) {
        payment.setMember(member);
        payment.setMembership(membership);
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(request.getStatus() == null ? PaymentStatus.SUCCESS : request.getStatus());
        payment.setTransactionRef(request.getTransactionRef());
        payment.setTransactionDate(request.getTransactionDate());
    }

    public PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getMember().getId(),
                payment.getMembership().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionRef(),
                payment.getTransactionDate()
        );
    }

    public PaymentSummaryResponse toSummaryResponse(Payment payment) {
        return new PaymentSummaryResponse(
                payment.getId(),
                payment.getMembership().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionDate()
        );
    }
}
