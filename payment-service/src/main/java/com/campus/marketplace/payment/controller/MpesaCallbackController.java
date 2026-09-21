package com.campus.marketplace.payment.controller;

import com.campus.marketplace.payment.entity.Payment;
import com.campus.marketplace.payment.entity.PaymentStatus;
import com.campus.marketplace.payment.event.PaymentCompletedEvent;
import com.campus.marketplace.payment.event.producer.PaymentEventProducer;
import com.campus.marketplace.payment.repository.PaymentRepository;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/payments/mpesa/callback")
public class MpesaCallbackController {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    public MpesaCallbackController(PaymentRepository paymentRepository, 
                                  PaymentEventProducer paymentEventProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<String> handleMpesaCallback(@RequestBody Map<String, Object> callbackData) {
        try {
            System.out.println("Received M-Pesa callback: " + callbackData);
            
            // M-Pesa callback structure
            Map<String, Object> body = (Map<String, Object>) callbackData.get("Body");
            if (body == null) {
                return ResponseEntity.badRequest().body("Invalid callback structure: Body missing");
            }
            
            Map<String, Object> stkCallback = (Map<String, Object>) body.get("stkCallback");
            if (stkCallback == null) {
                return ResponseEntity.badRequest().body("Invalid callback structure: stkCallback missing");
            }
            
            String checkoutRequestID = (String) stkCallback.get("CheckoutRequestID");
            String resultCode = String.valueOf(stkCallback.get("ResultCode"));
            String resultDesc = (String) stkCallback.get("ResultDesc");
            
            System.out.println("CheckoutRequestID: " + checkoutRequestID);
            System.out.println("ResultCode: " + resultCode);
            System.out.println("ResultDesc: " + resultDesc);
            
            if (checkoutRequestID == null || checkoutRequestID.isBlank()) {
                return ResponseEntity.badRequest().body("CheckoutRequestID missing");
            }

            Payment payment = paymentRepository.findByTransactionReference(checkoutRequestID)
                .orElseThrow(() -> new RuntimeException("Payment not found for CheckoutRequestID: " + checkoutRequestID));

            // Safaricom can deliver the same callback more than once.
            if (PaymentStatus.COMPLETED.equals(payment.getStatus())) {
                return ResponseEntity.ok("Callback already processed");
            }

            if ("0".equals(resultCode)) {
                payment.setStatus(PaymentStatus.COMPLETED);
                paymentRepository.save(payment);
                
                // Notify Order Service that payment is complete
                paymentEventProducer.sendPaymentCompletedEvent(
                    new PaymentCompletedEvent(payment.getOrderId())
                );
                
                System.out.println("Payment completed for order: " + payment.getOrderId());
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
                System.out.println("Payment failed for order: " + payment.getOrderId() + " - " + resultDesc);
            }
            
            return ResponseEntity.ok("Callback processed successfully");
            
        } catch (Exception e) {
            System.err.println("Error processing callback: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error processing callback: " + e.getMessage());
        }
    }
}
