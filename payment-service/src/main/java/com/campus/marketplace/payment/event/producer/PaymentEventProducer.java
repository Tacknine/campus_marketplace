package com.campus.marketplace.payment.event.producer;

import com.campus.marketplace.payment.event.PaymentCompletedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
public class PaymentEventProducer {

    private static final Logger logger = Logger.getLogger(PaymentEventProducer.class.getName());
    private static final String TOPIC = "payment-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPaymentCompletedEvent(PaymentCompletedEvent event) {
        try {
            logger.info("Publishing payment completed event for order ID: " + event.getOrderId());
            kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event);
            logger.info("Payment event sent successfully for order ID: " + event.getOrderId());
        } catch (Exception e) {
            logger.severe("Failed to send Kafka event for order ID " + event.getOrderId() + ": " + e.getMessage());
        }
    }
}