package com.campus.marketplace.payment.service;

import com.campus.marketplace.payment.dto.request.RecordPaymentRequest;
import com.campus.marketplace.payment.dto.response.PaymentResponse;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    PaymentResponse recordPayment(RecordPaymentRequest request);
    PaymentResponse recordCashPayment(Long orderId, BigDecimal amount);
    PaymentResponse getPaymentByOrderId(Long orderId);

    List<PaymentResponse> getAllPayments();

    PaymentResponse getPaymentById(Long id);
}
