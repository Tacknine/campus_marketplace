package com.campus.marketplace.payment.event.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.campus.marketplace.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class OrderEventConsumer {

    private static final Logger logger = Logger.getLogger(OrderEventConsumer.class.getName());

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    public OrderEventConsumer(PaymentService paymentService, ObjectMapper objectMapper) {
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-events", groupId = "payment-service-group")
    public void consumeOrderEvent(String message) {
        logger.info("Received order event message in payment: " + message);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            String status = (String) event.get("status");

            logger.info("Order status: " + status + ", processing payment...");

            if ("ORDER_COMPLETED".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status)) {
                Long orderId = Long.valueOf(event.get("orderId").toString());
                BigDecimal totalPrice = new BigDecimal(event.get("totalPrice").toString());

                logger.info("Recording cash payment for Order ID: " + orderId + " with amount: " + totalPrice);
                paymentService.recordCashPayment(orderId, totalPrice);
                logger.info("Payment recorded successfully for Order ID: " + orderId);
            } else {
                logger.info("Order status '" + status + "' does not require payment processing. Skipping.");
            }
        } catch (Exception e) {
            logger.severe("Error processing order event in payment: " + message + " - " + e.getMessage());
        }
    }
}