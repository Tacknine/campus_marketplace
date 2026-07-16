package com.campus.marketplace.tracking.controller;

import com.campus.marketplace.tracking.entity.Request;
import com.campus.marketplace.tracking.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    @Autowired
    private RequestRepository requestRepository;

    @PostMapping
    public ResponseEntity<?> createRequest(@RequestBody Map<String, Object> payload) {
        Request request = new Request();
        request.setUserId(Long.valueOf(payload.get("userId").toString()));
        request.setProductId(Long.valueOf(payload.get("productId").toString()));
        request.setQuantity(Integer.valueOf(payload.get("quantity").toString()));
        request.setDeliveryLocation(payload.get("deliveryLocation").toString());
        request.setStatus("PENDING");
        request.setCreatedAt(new Date());

        Request saved = requestRepository.save(request);
        return ResponseEntity.ok(Map.of("success", true, "message", "Request created", "data", saved));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserRequests(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("success", true, "data", requestRepository.findByUserId(userId)));
    }
}