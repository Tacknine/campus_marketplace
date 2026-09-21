package com.campus.marketplace.payment.controller;

import com.campus.marketplace.payment.dto.request.RecordPaymentRequest;
import com.campus.marketplace.payment.dto.response.PaymentResponse;
import com.campus.marketplace.payment.service.PaymentService;
import com.campus.marketplace.payment.wrapper.ApiResponse;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Generic payment endpoint - handles both CASH and MPESA
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(@Valid @RequestBody RecordPaymentRequest request) {
        PaymentResponse response = paymentService.recordPayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", response));
    }

    // Cash payment endpoint
    @PostMapping("/cash")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordCashPayment(
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount) {
        PaymentResponse response = paymentService.recordCashPayment(orderId, amount);
        return ResponseEntity.ok(ApiResponse.success("Cash payment recorded successfully", response));
    }

    // M-Pesa payment endpoint
    @PostMapping("/mpesa")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordMpesaPayment(
            @Valid @RequestBody RecordPaymentRequest request) {
        // Ensure method is MPESA
        request.setMethod("MPESA");
        PaymentResponse response = paymentService.recordPayment(request);
        return ResponseEntity.ok(ApiResponse.success("M-Pesa payment initiated successfully", response));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(@PathVariable Long orderId) {
        PaymentResponse response = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        List<PaymentResponse> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        PaymentResponse response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}