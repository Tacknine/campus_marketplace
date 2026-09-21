package com.campus.marketplace.payment.event.producer;

import com.campus.marketplace.payment.event.PaymentCompletedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class PaymentEventProducer {

    private static final Logger logger = Logger.getLogger(PaymentEventProducer.class.getName());
    private static final String TOPIC = "payment-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public PaymentEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${spring.kafka.enabled:true}") boolean kafkaEnabled) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
        logger.info("📨 Kafka enabled: " + kafkaEnabled);
    }

    public void sendPaymentCompletedEvent(PaymentCompletedEvent event) {
        if (!kafkaEnabled) {
            logger.info("📨 Kafka is disabled. Event not sent for Order ID: " + event.getOrderId());
            return;
        }
        
        try {
            logger.info("📤 Publishing payment completed event for order ID: " + event.getOrderId());
            kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event);
            logger.info("✅ Payment event sent successfully for order ID: " + event.getOrderId());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "❌ Failed to send Kafka event for order ID " + event.getOrderId() + ": " + e.getMessage(), e);
        }
    }
}