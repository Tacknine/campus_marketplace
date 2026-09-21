package com.campus.marketplace.order.event.producer;

import com.campus.marketplace.order.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventProducer.class);

    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderEventProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderEvent(OrderEvent event) {
        try {
            kafkaTemplate.send(TOPIC, String.valueOf(event.getOrderId()), event);
            logger.info("📤 Sent order event to Kafka: type={}, orderId={}",
                    event.getEventType(), event.getOrderId());
        } catch (Exception e) {
            logger.error("❌ Failed to send order event to Kafka: {}", e.getMessage(), e);
        }
    }
}