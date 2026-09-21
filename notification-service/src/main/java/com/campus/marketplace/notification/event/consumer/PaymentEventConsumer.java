package com.campus.marketplace.notification.event.consumer;

import com.campus.marketplace.notification.event.dto.PaymentCompletedEvent;
import com.campus.marketplace.notification.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class PaymentEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Value("${order.service.url:http://order-service:8083}")
    private String orderServiceUrl;

    @Value("${user.service.url:http://auth-service:8081}")
    private String userServiceUrl;

    public PaymentEventConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate();
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-service-group")
    public void consumePaymentEvent(String message) {
        logger.info("📨 Received payment event: {}", message);
        try {
            PaymentCompletedEvent event = objectMapper.readValue(message, PaymentCompletedEvent.class);
            String status = event.getStatus();

            if ("PAYMENT_COMPLETED".equals(status)) {
                sendPaymentCompletedEmail(event);
            } else {
                logger.warn("⚠️ Unknown payment status: {}", status);
            }
        } catch (Exception e) {
            logger.error("❌ Failed to process payment event: {}", e.getMessage(), e);
        }
    }

    private void sendPaymentCompletedEmail(PaymentCompletedEvent event) {
        Long orderId = event.getOrderId();

        // 1. Chukua order details kutoka order-service
        Map<String, Object> order = fetchOrder(orderId);
        if (order == null) {
            logger.warn("⚠️ Cannot fetch order {} — skipping email", orderId);
            return;
        }

        Long buyerId = ((Number) order.get("buyerId")).longValue();
        Long sellerId = ((Number) order.get("sellerId")).longValue();

        // 2. Chukua emails kutoka auth-service
        String buyerEmail = fetchUserEmail(buyerId);
        String sellerEmail = fetchUserEmail(sellerId);

        // 3. Tuma email kwa buyer
        if (buyerEmail != null && !buyerEmail.isBlank()) {
            String subject = "✅ Malipo ya Order #" + orderId + " Yamekamilika!";
            String body = String.format(
                    "Habari,\n\n" +
                            "Malipo yako ya order #%d yamekamilika kwa mafanikio!\n\n" +
                            "💰 Hali: %s\n\n" +
                            "Order yako inaandaliwa kwa usafirishaji.\n\n" +
                            "Asante!\n" +
                            "Campus Marketplace Team",
                    orderId, event.getStatus()
            );
            notificationService.sendEmail(buyerEmail, subject, body);
            logger.info("📧 Payment email sent to buyer: {}", buyerEmail);
        }

        // 4. Tuma email kwa seller
        if (sellerEmail != null && !sellerEmail.isBlank()) {
            String subject = "✅ Malipo ya Order #" + orderId + " Yamekamilika";
            String body = String.format(
                    "Habari,\n\n" +
                            "Malipo ya order #%d yamekamilika kwa mafanikio!\n\n" +
                            "Tafadhali anza kuandaa order kwa usafirishaji.\n\n" +
                            "Asante!\n" +
                            "Campus Marketplace Team",
                    orderId
            );
            notificationService.sendEmail(sellerEmail, subject, body);
            logger.info("📧 Payment email sent to seller: {}", sellerEmail);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchOrder(Long orderId) {
        try {
            return restTemplate.getForObject(
                    orderServiceUrl + "/api/orders/" + orderId,
                    Map.class);
        } catch (Exception e) {
            logger.warn("⚠️ Failed to fetch order {}: {}", orderId, e.getMessage());
            return null;
        }
    }

    private String fetchUserEmail(Long userId) {
        if (userId == null) return null;
        try {
            return restTemplate.getForObject(
                    userServiceUrl + "/api/users/" + userId + "/email",
                    String.class);
        } catch (Exception e) {
            logger.warn("⚠️ Failed to fetch email for user {}: {}", userId, e.getMessage());
            return null;
        }
    }
}