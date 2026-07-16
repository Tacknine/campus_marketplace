package com.campus.marketplace.product.event.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.campus.marketplace.product.event.OrderAcceptedEvent;
import com.campus.marketplace.product.event.StockReducedEvent;
import com.campus.marketplace.product.event.StockReductionFailedEvent;
import com.campus.marketplace.product.event.producer.ProductEventProducer;
import com.campus.marketplace.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final ProductService productService;
    private final ProductEventProducer productEventProducer;
    private final ObjectMapper objectMapper;

    public OrderEventConsumer(ProductService productService,
                              ProductEventProducer productEventProducer,
                              ObjectMapper objectMapper) {
        this.productService = productService;
        this.productEventProducer = productEventProducer;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-events", groupId = "product-service-group")
    public void consumeOrderEvent(String message) {
        logger.info("Received order event message: {}", message);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            String status = (String) event.get("status");

            if ("ORDER_ACCEPTED".equalsIgnoreCase(status) || "ACCEPTED".equalsIgnoreCase(status)) {
                Long orderId = Long.valueOf(event.get("orderId").toString());
                logger.info("Processing stock reduction for Order ID: {}", orderId);
                
                // Map the items list
                OrderAcceptedEvent orderAcceptedEvent = objectMapper.readValue(message, OrderAcceptedEvent.class);
                
                try {
                    productService.decreaseStockForOrder(orderId, orderAcceptedEvent.getItems());
                    
                    // Publish success event
                    productEventProducer.sendStockReducedEvent(new StockReducedEvent(orderId));
                    logger.info("Successfully reduced stock for Order ID: {}", orderId);
                } catch (Exception e) {
                    logger.error("Failed to reduce stock for Order ID: {}", orderId, e);
                    // Publish failure event
                    productEventProducer.sendStockReductionFailedEvent(
                            new StockReductionFailedEvent(orderId, e.getMessage())
                    );
                }
            }
        } catch (Exception e) {
            logger.error("Error parsing order event: {}", message, e);
        }
    }
}
