package com.campus.marketplace.payment.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class KorapayService {

    @Value("${payment.gateway.korapay.secret-key}")
    private String secretKey;

    @Value("${payment.gateway.korapay.base-url}")
    private String baseUrl;

    @Value("${payment.gateway.korapay.callback-url}")
    private String callbackUrl;

    private final RestTemplate restTemplate;

    public KorapayService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Kuanzisha malipo na kupata checkout_url.
     * ✅ Sasa inapokea orderId kwa ajili ya redirect_url.
     */
    public Map<String, Object> initializeCharge(Long amount, String currency, String customerEmail,
                                                 String customerName, String reference, Long orderId) {
        int amountInt = amount.intValue();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(secretKey);

        Map<String, Object> body = new HashMap<>();
        body.put("amount", amountInt);
        body.put("currency", currency);
        body.put("reference", reference);
        body.put("notification_url", callbackUrl);
        body.put("redirect_url", "http://localhost:4200/payment-complete/" + orderId);  // ✅ Sasa orderId ipo
        body.put("narration", "Payment for Order " + reference);

        Map<String, String> customer = new HashMap<>();
        customer.put("email", customerEmail);
        customer.put("name", customerName);
        body.put("customer", customer);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        String url = baseUrl + "/merchant/api/v1/charges/initialize";

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Korapay initialization failed: " + e.getMessage(), e);
        }
    }

    /**
     * Kuthibitisha hali ya malipo kwa kutumia reference.
     */
    public Map<String, Object> verifyCharge(String reference) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(secretKey);

        HttpEntity<Void> request = new HttpEntity<>(headers);
        String url = baseUrl + "/merchant/api/v1/charges/" + reference;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Korapay verification failed: " + e.getMessage(), e);
        }
    }
}