package com.campus.marketplace.order.event.producer;

import com.campus.marketplace.order.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventProducer.class);

    // ✅ ONDOA KafkaTemplate - HAKUNA PARAMETER KWA CONSTRUCTOR
    public OrderEventProducer() {
        // Kafka disabled - no dependency
    }

    public void sendOrderEvent(OrderEvent event) {
        // Just log instead of sending to Kafka
        logger.info("Order event (Kafka disabled): OrderId={}, Status={}",
                event.getOrderId(), event.getStatus());
        System.out.println("📦 Order Event: " + event.getOrderId() + " - " + event.getStatus());
    }
}