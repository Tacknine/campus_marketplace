package com.campus.marketplace.payment.controller;

import com.campus.marketplace.payment.dto.request.RecordPaymentRequest;
import com.campus.marketplace.payment.dto.response.PaymentResponse;
import com.campus.marketplace.payment.service.PaymentService;
import com.campus.marketplace.payment.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(@Valid @RequestBody RecordPaymentRequest request) {
        PaymentResponse response = paymentService.recordPayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", response));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(@PathVariable Long orderId) {
        PaymentResponse response = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ✅ Ongeza hizi
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        List<PaymentResponse> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.success(payments));
    }



    @PostMapping("/cash")
    public ResponseEntity<ApiResponse<PaymentResponse>> recordCashPayment(
            @RequestParam Long orderId,
            @RequestParam BigDecimal amount) {
        PaymentResponse response = paymentService.recordCashPayment(orderId, amount);
        return ResponseEntity.ok(ApiResponse.success("Cash payment recorded successfully", response));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        PaymentResponse response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}