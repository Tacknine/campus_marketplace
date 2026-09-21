package com.campus.marketplace.notification.event.consumer;

import com.campus.marketplace.notification.event.dto.OrderEvent;
import com.campus.marketplace.notification.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final NotificationService emailService;
    private final ObjectMapper objectMapper;

    public OrderEventConsumer(NotificationService emailService, ObjectMapper objectMapper) {
        this.emailService = emailService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-events", groupId = "notification-service-group")
    public void consumeOrderEvent(String message) {
        logger.info("📨 Received order event: {}", message);

        try {
            OrderEvent event = objectMapper.readValue(message, OrderEvent.class);

            String eventType = event.getEventType();
            logger.info("📋 Processing order event: {} for order #{}", eventType, event.getOrderId());

            if (eventType == null) {
                logger.warn("⚠️ Event type is null — cannot process");
                return;
            }

            switch (eventType) {
                case "ORDER_CREATED"   -> sendOrderCreatedEmail(event);
                case "ORDER_ACCEPTED"  -> sendOrderAcceptedEmail(event);
                case "ORDER_REJECTED"  -> sendOrderRejectedEmail(event);
                case "ORDER_DELIVERED" -> sendOrderDeliveredEmail(event);
                case "ORDER_COMPLETED" -> sendOrderCompletedEmail(event);
                case "ORDER_CANCELLED" -> sendOrderCancelledEmail(event);
                default -> logger.warn("⚠️ Unknown event type: {}", eventType);
            }

        } catch (Exception e) {
            logger.error("❌ Failed to process order event: {}", e.getMessage(), e);
        }
    }

    // 1. ORDER CREATED — Buyer
    private void sendOrderCreatedEmail(OrderEvent event) {
        String subject = "✅ Order #" + event.getOrderId() + " Imetengenezwa!";

        String body = String.format(
                "Habari,\n\n" +
                        "Order yako #%d imetengenezwa kwa mafanikio!\n\n" +
                        "📦 Maelezo ya Order:\n" +
                        "----------------------------------------\n" +
                        "Jumla: TSh %.2f\n" +
                        "Anwani: %s\n" +
                        "Simu: %s\n" +
                        "Hali: %s\n\n" +
                        "📋 Bidhaa:\n%s\n\n" +
                        "Tafadhali lipia ili kuendelea na usafirishaji.\n\n" +
                        "Asante!\n" +
                        "Campus Marketplace Team",
                event.getOrderId(),
                event.getTotalPrice(),
                event.getDeliveryAddress(),
                event.getContactPhone(),
                event.getStatus(),
                formatItems(event.getItems())
        );

        emailService.sendEmail(event.getBuyerEmail(), subject, body);
        logger.info("📧 Order created email sent to buyer: {}", event.getBuyerEmail());
    }

    // 2. ORDER ACCEPTED — Buyer
    private void sendOrderAcceptedEmail(OrderEvent event) {
        String subject = "✅ Order #" + event.getOrderId() + " Imekubaliwa!";

        String body = String.format(
                "Habari,\n\n" +
                        "Order yako #%d imekubaliwa na muuzaji!\n\n" +
                        "📦 Maelezo ya Order:\n" +
                        "----------------------------------------\n" +
                        "Jumla: TSh %.2f\n" +
                        "Anwani: %s\n" +
                        "Hali: %s\n\n" +
                        "Bidhaa zako zinaandaliwa kwa usafirishaji.\n\n" +
                        "Asante!\n" +
                        "Campus Marketplace Team",
                event.getOrderId(),
                event.getTotalPrice(),
                event.getDeliveryAddress(),
                event.getStatus()
        );

        emailService.sendEmail(event.getBuyerEmail(), subject, body);
        logger.info("📧 Order accepted email sent to buyer: {}", event.getBuyerEmail());
    }

    // 3. ORDER REJECTED — Buyer
    private void sendOrderRejectedEmail(OrderEvent event) {
        String subject = "❌ Order #" + event.getOrderId() + " Imekataliwa";

        String body = String.format(
                "Habari,\n\n" +
                        "Order yako #%d imekataliwa na muuzaji.\n\n" +
                        "📦 Maelezo ya Order:\n" +
                        "----------------------------------------\n" +
                        "Jumla: TSh %.2f\n" +
                        "Hali: %s\n\n" +
                        "Tafadhali wasiliana na muuzaji kwa maelezo zaidi.\n\n" +
                        "Samahani kwa usumbufu.\n" +
                        "Campus Marketplace Team",
                event.getOrderId(),
                event.getTotalPrice(),
                event.getStatus()
        );

        emailService.sendEmail(event.getBuyerEmail(), subject, body);
        logger.info("📧 Order rejected email sent to buyer: {}", event.getBuyerEmail());
    }

    // 4. ORDER DELIVERED — Buyer
    private void sendOrderDeliveredEmail(OrderEvent event) {
        String subject = "📦 Order #" + event.getOrderId() + " Imewasili!";

        String body = String.format(
                "Habari,\n\n" +
                        "🎉 Order yako #%d imewasili!\n\n" +
                        "📦 Maelezo ya Order:\n" +
                        "----------------------------------------\n" +
                        "Jumla: TSh %.2f\n" +
                        "Anwani: %s\n" +
                        "Hali: %s\n\n" +
                        "📋 Bidhaa:\n%s\n\n" +
                        "Asante sana kwa kununua kupitia Campus Marketplace!\n" +
                        "Karudi tena! 🎉\n\n" +
                        "Campus Marketplace Team",
                event.getOrderId(),
                event.getTotalPrice(),
                event.getDeliveryAddress(),
                event.getStatus(),
                formatItems(event.getItems())
        );

        emailService.sendEmail(event.getBuyerEmail(), subject, body);
        logger.info("📧 Order delivered email sent to buyer: {}", event.getBuyerEmail());
    }

    // 5. ORDER COMPLETED — Buyer + Seller
    private void sendOrderCompletedEmail(OrderEvent event) {
        String subject = "✅ Order #" + event.getOrderId() + " Imekamilika!";

        String body = String.format(
                "Habari,\n\n" +
                        "Order #%d imekamilika kwa mafanikio!\n\n" +
                        "📦 Maelezo ya Order:\n" +
                        "----------------------------------------\n" +
                        "Jumla: TSh %.2f\n" +
                        "Hali: %s\n\n" +
                        "Asante kwa kutumia Campus Marketplace!\n\n" +
                        "Campus Marketplace Team",
                event.getOrderId(),
                event.getTotalPrice(),
                event.getStatus()
        );

        emailService.sendEmail(event.getBuyerEmail(), subject, body);
        emailService.sendEmail(event.getSellerEmail(), subject, body);

        logger.info("📧 Order completed emails sent to buyer: {} and seller: {}",
                event.getBuyerEmail(), event.getSellerEmail());
    }

    // 6. ORDER CANCELLED — Buyer
    private void sendOrderCancelledEmail(OrderEvent event) {
        String subject = "❌ Order #" + event.getOrderId() + " Imefutwa";

        String body = String.format(
                "Habari,\n\n" +
                        "Order #%d imefutwa.\n\n" +
                        "📦 Maelezo ya Order:\n" +
                        "----------------------------------------\n" +
                        "Jumla: TSh %.2f\n" +
                        "Hali: %s\n\n" +
                        "Asante!\n" +
                        "Campus Marketplace Team",
                event.getOrderId(),
                event.getTotalPrice(),
                event.getStatus()
        );

        emailService.sendEmail(event.getBuyerEmail(), subject, body);
        logger.info("📧 Order cancelled email sent to buyer: {}", event.getBuyerEmail());
    }

    private String formatItems(List<OrderEvent.OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return "  - Hakuna bidhaa";
        }

        StringBuilder sb = new StringBuilder();
        for (OrderEvent.OrderItem item : items) {
            sb.append(String.format(
                    "  - %s: %d x TSh %.2f = TSh %.2f\n",
                    item.getProductName(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity()))
            ));
        }
        return sb.toString();
    }
}