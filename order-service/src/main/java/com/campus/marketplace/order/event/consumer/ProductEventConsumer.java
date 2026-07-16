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
public class ProductEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ProductEventConsumer.class);

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public ProductEventConsumer(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "product-events", groupId = "order-service-group")
    public void consumeProductEvent(String message) {
        logger.info("Received product event message: {}", message);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            Long orderId = Long.valueOf(event.get("orderId").toString());

            // Check if it is a StockReducedEvent (contains orderId) or StockReductionFailedEvent (contains reason)
            if (event.containsKey("reason")) {
                String reason = (String) event.get("reason");
                logger.warn("Stock reduction failed for Order ID: {} due to: {}. Rejecting/Failing order.", orderId, reason);
                orderService.updateOrderStatus(orderId, OrderStatus.STOCK_REDUCTION_FAILED);
            } else {
                logger.info("Stock reduced successfully for Order ID: {}. Updating order status.", orderId);
                orderService.updateOrderStatus(orderId, OrderStatus.STOCK_REDUCED);
            }
        } catch (Exception e) {
            logger.error("Error processing product event: {}", message, e);
        }
    }
}
