package com.fitflow.payment.repository;

import com.fitflow.payment.entity.Payment;
import com.fitflow.payment.enums.PaymentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByMembership_Id(Long membershipId);

    List<Payment> findByStatus(PaymentStatus status);

    boolean existsByTransactionRef(String transactionRef);

    boolean existsByTransactionRefAndIdNot(String transactionRef, Long id);
}
