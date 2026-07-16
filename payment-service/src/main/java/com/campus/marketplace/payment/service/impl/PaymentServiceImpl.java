package com.campus.marketplace.payment.service.impl;

import com.campus.marketplace.payment.dto.request.RecordPaymentRequest;
import com.campus.marketplace.payment.dto.response.PaymentResponse;
import com.campus.marketplace.payment.entity.Payment;
import com.campus.marketplace.payment.entity.PaymentStatus;
import com.campus.marketplace.payment.event.PaymentCompletedEvent;
import com.campus.marketplace.payment.event.producer.PaymentEventProducer;
import com.campus.marketplace.payment.mapper.PaymentMapper;
import com.campus.marketplace.payment.repository.PaymentRepository;
import com.campus.marketplace.payment.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    public PaymentServiceImpl(PaymentRepository paymentRepository, PaymentEventProducer paymentEventProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Override
    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest request) {
        if (paymentRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException("Payment for Order ID " + request.getOrderId() + " has already been recorded");
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus(PaymentStatus.COMPLETED); // As cash payment is received physically
        payment.setMethod(request.getMethod().toUpperCase());
        payment.setTransactionReference(request.getTransactionReference() != null ? request.getTransactionReference() : UUID.randomUUID().toString());

        Payment saved = paymentRepository.save(payment);

        // Notify Order Service of payment completion
        paymentEventProducer.sendPaymentCompletedEvent(new PaymentCompletedEvent(saved.getOrderId()));

        return PaymentMapper.toPaymentResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse recordCashPayment(Long orderId, BigDecimal amount) {
        if (paymentRepository.findByOrderId(orderId).isPresent()) {
            // Already paid, ignore
            return PaymentMapper.toPaymentResponse(paymentRepository.findByOrderId(orderId).get());
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setMethod("CASH");
        payment.setTransactionReference("CASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Payment saved = paymentRepository.save(payment);

        // Notify Order Service
        paymentEventProducer.sendPaymentCompletedEvent(new PaymentCompletedEvent(saved.getOrderId()));

        return PaymentMapper.toPaymentResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment details not found for Order ID: " + orderId));
        return PaymentMapper.toPaymentResponse(payment);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(PaymentMapper::toPaymentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
        return PaymentMapper.toPaymentResponse(payment);  // ✅ Tumia PaymentMapper consistently
    }
}
