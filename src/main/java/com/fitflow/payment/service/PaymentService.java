package com.fitflow.payment.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.entity.Member;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.membership.entity.Membership;
import com.fitflow.membership.repository.MembershipRepository;
import com.fitflow.payment.dto.PaymentRequest;
import com.fitflow.payment.dto.PaymentResponse;
import com.fitflow.payment.dto.PaymentSummaryResponse;
import com.fitflow.payment.entity.Payment;
import com.fitflow.payment.enums.PaymentStatus;
import com.fitflow.payment.mapper.PaymentMapper;
import com.fitflow.payment.repository.PaymentRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentMapper paymentMapper;

    public PaymentResponse createPayment(PaymentRequest request) {
        validateTransactionReference(request.getTransactionRef(), null);
        Member member = findMemberById(request.getMemberId());
        Membership membership = findMembershipById(request.getMembershipId());
        validateMembershipOwner(request.getMemberId(), membership);

        return paymentMapper.toResponse(
                paymentRepository.save(paymentMapper.toEntity(request, member, membership))
        );
    }

    @Transactional(readOnly = true)
    public PaginationResponse<PaymentSummaryResponse> getAllPayments(
            int page, int size, String sortBy, String direction, Long memberId, PaymentStatus status
    ) {
        Page<Payment> payments = paymentRepository.search(
                memberId,
                status,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "amount", "paymentMethod", "status", "transactionRef",
                                "transactionDate", "createdAt"))
        );
        return PaginationResponse.from(payments.map(paymentMapper::toSummaryResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        return paymentMapper.toResponse(findPaymentById(id));
    }

    public PaymentResponse updatePayment(Long id, PaymentRequest request) {
        Payment payment = findPaymentById(id);
        validateTransactionReference(request.getTransactionRef(), id);
        Member member = findMemberById(request.getMemberId());
        Membership membership = findMembershipById(request.getMembershipId());
        validateMembershipOwner(request.getMemberId(), membership);

        paymentMapper.updateEntity(request, payment, member, membership);
        return paymentMapper.toResponse(paymentRepository.save(payment));
    }

    public PaymentResponse deletePayment(Long id) {
        Payment payment = findPaymentById(id);
        PaymentResponse response = paymentMapper.toResponse(payment);
        paymentRepository.delete(payment);
        return response;
    }

    private Payment findPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

    private Membership findMembershipById(Long id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + id));
    }

    private void validateMembershipOwner(Long memberId, Membership membership) {
        if (!membership.getMember().getId().equals(memberId)) {
            throw new BadRequestException("Payment member must match the membership member");
        }
    }

    private void validateTransactionReference(String transactionRef, Long paymentId) {
        if (transactionRef == null || transactionRef.isBlank()) {
            return;
        }

        boolean duplicate = paymentId == null
                ? paymentRepository.existsByTransactionRef(transactionRef)
                : paymentRepository.existsByTransactionRefAndIdNot(transactionRef, paymentId);
        if (duplicate) {
            throw new DuplicateResourceException("A payment with this transaction reference already exists");
        }
    }
}
