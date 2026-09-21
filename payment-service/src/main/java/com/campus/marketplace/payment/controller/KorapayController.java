package com.campus.marketplace.payment.controller;

import com.campus.marketplace.payment.service.impl.KorapayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments/korapay")
public class KorapayController {

    private final KorapayService korapayService;

    public KorapayController(KorapayService korapayService) {
        this.korapayService = korapayService;
    }

    /**
     * Endpoint ya kuanzisha malipo.
     * Mfano: POST /api/payments/korapay/initialize
     */
    @PostMapping("/initialize")
    public ResponseEntity<?> initializePayment(@RequestBody Map<String, Object> request) {
        try {
            Long amount = Long.valueOf(request.get("amount").toString());
            String currency = request.getOrDefault("currency", "TZS").toString();
            String email = request.get("email").toString();
            String name = request.getOrDefault("name", "Customer").toString();
            String reference = request.get("reference").toString();
            Long orderId = Long.valueOf(request.get("orderId").toString());

            Map<String, Object> response = korapayService.initializeCharge(
                    amount, currency, email, name, reference, orderId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Webhook endpoint inayopokea arifa za malipo kutoka Korapay.
     */
    @PostMapping({"/webhook", "/callback"})
    public ResponseEntity<?> handleWebhook(@RequestBody Map<String, Object> payload) {
        System.out.println("=== Korapay Webhook Received ===");
        System.out.println("Payload: " + payload);
        return ResponseEntity.ok().body(Map.of("status", "success"));
    }

    /**
     * Kuthibitisha hali ya malipo kwa reference.
     */
    @GetMapping("/verify/{reference}")
    public ResponseEntity<?> verifyPayment(@PathVariable String reference) {
        try {
            Map<String, Object> response = korapayService.verifyCharge(reference);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}