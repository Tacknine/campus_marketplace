package com.campus.marketplace.payment.service.impl;

import com.campus.marketplace.payment.dto.StkPushResponse;
import com.campus.marketplace.payment.dto.request.RecordPaymentRequest;
import com.campus.marketplace.payment.dto.response.PaymentResponse;
import com.campus.marketplace.payment.entity.Payment;
import com.campus.marketplace.payment.entity.PaymentStatus;
import com.campus.marketplace.payment.event.PaymentCompletedEvent;
import com.campus.marketplace.payment.event.producer.PaymentEventProducer;
import com.campus.marketplace.payment.mapper.PaymentMapper;
import com.campus.marketplace.payment.repository.PaymentRepository;
import com.campus.marketplace.payment.service.PaymentService;
import com.campus.marketplace.payment.service.external.MpesaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;
    private final MpesaService mpesaService;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              PaymentEventProducer paymentEventProducer,
                              MpesaService mpesaService) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
        this.mpesaService = mpesaService;
    }

    @Override
    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest request) {
        Optional<Payment> existingPayment = paymentRepository.findByOrderId(request.getOrderId());
        if (existingPayment.isPresent()) {
            throw new RuntimeException("Payment for Order ID " + request.getOrderId() + " has already been recorded");
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());

        String method = request.getMethod().trim().toUpperCase(Locale.ROOT);

        if ("MPESA".equals(method)) {
            if (request.getPhoneNumber() == null || request.getPhoneNumber().isEmpty()) {
                throw new RuntimeException("Phone number is required for M-Pesa payments");
            }

            try {
                StkPushResponse stkResponse = mpesaService.stkPush(request.getPhoneNumber(), request.getAmount());

                if (!"0".equals(stkResponse.getResponseCode()) || stkResponse.getCheckoutRequestID() == null) {
                    throw new RuntimeException("M-Pesa rejected the request: " + stkResponse.getResponseDescription());
                }

                payment.setStatus(PaymentStatus.PENDING);
                payment.setMethod("MPESA");
                payment.setTransactionReference(stkResponse.getCheckoutRequestID());

                Payment saved = paymentRepository.save(payment);
                return PaymentMapper.toPaymentResponse(saved);

            } catch (Exception e) {
                throw new RuntimeException("Failed to initiate M-Pesa payment: " + e.getMessage());
            }

        } else if ("KORAPAY".equals(method)) {
            payment.setStatus(PaymentStatus.PENDING);
            payment.setMethod("KORAPAY");
            payment.setTransactionReference(request.getTransactionReference() != null
                    ? request.getTransactionReference()
                    : "KORAPAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

            Payment saved = paymentRepository.save(payment);
            return PaymentMapper.toPaymentResponse(saved);

        } else if ("CASH".equals(method) || "CARD".equals(method) || "BANK_TRANSFER".equals(method)) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setMethod(method);
            payment.setTransactionReference(request.getTransactionReference() != null
                    ? request.getTransactionReference()
                    : UUID.randomUUID().toString());

            Payment saved = paymentRepository.save(payment);
            paymentEventProducer.sendPaymentCompletedEvent(new PaymentCompletedEvent(saved.getOrderId()));
            return PaymentMapper.toPaymentResponse(saved);
        } else {
            throw new IllegalArgumentException("Unsupported payment method: " + request.getMethod());
        }
    }

    @Override
    @Transactional
    public PaymentResponse recordCashPayment(Long orderId, BigDecimal amount) {
        Optional<Payment> existingPayment = paymentRepository.findByOrderId(orderId);
        if (existingPayment.isPresent()) {
            return PaymentMapper.toPaymentResponse(existingPayment.get());
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setMethod("CASH");
        payment.setTransactionReference("CASH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Payment saved = paymentRepository.save(payment);
        paymentEventProducer.sendPaymentCompletedEvent(new PaymentCompletedEvent(saved.getOrderId()));
        return PaymentMapper.toPaymentResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Optional<Payment> paymentOptional = paymentRepository.findByOrderId(orderId);
        if (!paymentOptional.isPresent()) {
            throw new RuntimeException("Payment details not found for Order ID: " + orderId);
        }
        return PaymentMapper.toPaymentResponse(paymentOptional.get());
    }

    @Override
    public PaymentResponse getPaymentByTransactionReference(String transactionReference) {
        Optional<Payment> paymentOptional = paymentRepository.findByTransactionReference(transactionReference);
        if (!paymentOptional.isPresent()) {
            throw new RuntimeException("Payment not found with transaction reference: " + transactionReference);
        }
        return PaymentMapper.toPaymentResponse(paymentOptional.get());
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(PaymentMapper::toPaymentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        Optional<Payment> paymentOptional = paymentRepository.findById(id);
        if (!paymentOptional.isPresent()) {
            throw new RuntimeException("Payment not found with id: " + id);
        }
        return PaymentMapper.toPaymentResponse(paymentOptional.get());
    }
}