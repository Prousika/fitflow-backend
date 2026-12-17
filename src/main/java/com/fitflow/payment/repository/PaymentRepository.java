package com.fitflow.payment.repository;

import com.fitflow.payment.entity.Payment;
import com.fitflow.payment.enums.PaymentStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByMembership_Id(Long membershipId);

    List<Payment> findByStatus(PaymentStatus status);

    boolean existsByTransactionRef(String transactionRef);

    boolean existsByTransactionRefAndIdNot(String transactionRef, Long id);

    @Query("""
            select p from Payment p
            where (:memberId is null or p.member.id = :memberId)
                and (:status is null or p.status = :status)
            """)
    Page<Payment> search(
            @Param("memberId") Long memberId,
            @Param("status") PaymentStatus status,
            Pageable pageable
    );
}
