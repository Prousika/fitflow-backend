package com.fitflow.payment.controller;

import com.fitflow.common.dto.ApiResponse;
import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.payment.dto.PaymentRequest;
import com.fitflow.payment.dto.PaymentResponse;
import com.fitflow.payment.dto.PaymentSummaryResponse;
import com.fitflow.payment.enums.PaymentStatus;
import com.fitflow.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "Create, review, update, and remove member payment records")

public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Create payment")
    
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody PaymentRequest request
    ) {
        PaymentResponse payment = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Payment created successfully", payment));
    }

    @Operation(summary = "Get payments")
    
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<PaymentSummaryResponse>>> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) PaymentStatus status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payments retrieved successfully",
                        paymentService.getAllPayments(page, size, sortBy, direction, memberId, status))
        );
    }

    @Operation(summary = "Get payment by ID")
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payment retrieved successfully", paymentService.getPaymentById(id))
        );
    }

    @Operation(summary = "Update payment")
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payment updated successfully", paymentService.updatePayment(id, request))
        );
    }

    @Operation(summary = "Delete payment")
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> deletePayment(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Payment deleted successfully", paymentService.deletePayment(id))
        );
    }
}
