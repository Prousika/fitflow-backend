package com.fitflow.payment.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.payment.dto.PaymentRequest;
import com.fitflow.payment.dto.PaymentResponse;
import com.fitflow.payment.dto.PaymentSummaryResponse;
import com.fitflow.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody PaymentRequest request
    ) {
        PaymentResponse payment = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Payment created successfully", payment));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentSummaryResponse>>> getAllPayments() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payments retrieved successfully", paymentService.getAllPayments())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payment retrieved successfully", paymentService.getPaymentById(id))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payment updated successfully", paymentService.updatePayment(id, request))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> deletePayment(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payment deleted successfully", paymentService.deletePayment(id))
        );
    }
}
