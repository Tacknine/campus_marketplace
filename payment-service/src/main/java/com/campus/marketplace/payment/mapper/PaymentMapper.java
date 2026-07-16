package com.campus.marketplace.payment.mapper;

import com.campus.marketplace.payment.dto.response.PaymentResponse;
import com.campus.marketplace.payment.entity.Payment;

public class PaymentMapper {

    public static PaymentResponse toPaymentResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getStatus().name(),
                payment.getMethod(),
                payment.getTransactionReference(),
                payment.getCreatedAt()
        );
    }
}
