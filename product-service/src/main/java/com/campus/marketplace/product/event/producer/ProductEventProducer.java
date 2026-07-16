package com.campus.marketplace.product.event.producer;

import com.campus.marketplace.product.event.StockReducedEvent;
import com.campus.marketplace.product.event.StockReductionFailedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ProductEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(ProductEventProducer.class);
    private static final String TOPIC = "product-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProductEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendStockReducedEvent(StockReducedEvent event) {
        logger.info("Publishing stock reduced event for order ID: {}", event.getOrderId());
        kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event);
    }

    public void sendStockReductionFailedEvent(StockReductionFailedEvent event) {
        logger.info("Publishing stock reduction failed event for order ID: {} due to: {}", event.getOrderId(), event.getReason());
        kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event);
    }
}
