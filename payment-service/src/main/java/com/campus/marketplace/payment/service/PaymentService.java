package com.campus.marketplace.payment.service;

import java.math.BigDecimal;
import java.util.List;

import com.campus.marketplace.payment.dto.request.RecordPaymentRequest;
import com.campus.marketplace.payment.dto.response.PaymentResponse;

public interface PaymentService {  // <-- HII NI INTERFACE
    PaymentResponse recordPayment(RecordPaymentRequest request);
    PaymentResponse recordCashPayment(Long orderId, BigDecimal amount);
    PaymentResponse getPaymentByOrderId(Long orderId);
    PaymentResponse getPaymentById(Long id);
    List<PaymentResponse> getAllPayments();
    PaymentResponse getPaymentByTransactionReference(String transactionReference);
}