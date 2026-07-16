package com.campus.marketplace.order.event.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.campus.marketplace.order.entity.OrderStatus;
import com.campus.marketplace.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "payment-events", groupId = "order-service-group")
    public void consumePaymentEvent(String message) {
        logger.info("Received payment event message: {}", message);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            Long orderId = Long.valueOf(event.get("orderId").toString());
            String status = (String) event.get("status");

            if ("PAYMENT_COMPLETED".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status)) {
                logger.info("Payment completed for Order ID: {}. Updating order status.", orderId);
                orderService.updateOrderStatus(orderId, OrderStatus.PAYMENT_COMPLETED);
            }
        } catch (Exception e) {
            logger.error("Error processing payment event: {}", message, e);
        }
    }
}
