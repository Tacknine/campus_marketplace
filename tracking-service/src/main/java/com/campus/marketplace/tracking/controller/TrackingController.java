package com.campus.marketplace.tracking.controller;

import com.campus.marketplace.tracking.dto.DeliveryResponse;
import com.campus.marketplace.tracking.dto.LocationUpdateRequest;
import com.campus.marketplace.tracking.dto.StartDeliveryRequest;
import com.campus.marketplace.tracking.service.TrackingService;
import com.campus.marketplace.tracking.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<DeliveryResponse>> startDelivery(@Valid @RequestBody StartDeliveryRequest request) {
        DeliveryResponse response = trackingService.startDelivery(request);
        return ResponseEntity.ok(ApiResponse.success("Delivery started successfully", response));
    }

    @PostMapping("/location")
    public ResponseEntity<ApiResponse<DeliveryResponse>> updateLocation(@Valid @RequestBody LocationUpdateRequest request) {
        DeliveryResponse response = trackingService.updateLocation(request);
        return ResponseEntity.ok(ApiResponse.success("Location updated", response));
    }

    @GetMapping("/live/{orderId}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> getLiveTracking(@PathVariable Long orderId) {
        DeliveryResponse response = trackingService.getLiveTracking(orderId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/delivery/{id}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> getDeliveryById(@PathVariable Long id) {
        DeliveryResponse response = trackingService.getDeliveryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> getDeliveryByOrderId(@PathVariable Long orderId) {
        DeliveryResponse response = trackingService.getDeliveryByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<ApiResponse<List<DeliveryResponse>>> getDeliveriesByDriver(@PathVariable Long driverId) {
        List<DeliveryResponse> response = trackingService.getDeliveriesByDriver(driverId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<ApiResponse<List<DeliveryResponse>>> getBuyerDeliveries(@PathVariable Long buyerId) {
        List<DeliveryResponse> response = trackingService.getBuyerDeliveries(buyerId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<DeliveryResponse>>> getActiveDeliveries() {
        List<DeliveryResponse> response = trackingService.getActiveDeliveries();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/complete/{orderId}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> completeDelivery(@PathVariable Long orderId) {
        DeliveryResponse response = trackingService.completeDelivery(orderId);
        return ResponseEntity.ok(ApiResponse.success("Delivery completed successfully", response));
    }

    @PostMapping("/cancel/{orderId}")
    public ResponseEntity<ApiResponse<DeliveryResponse>> cancelDelivery(@PathVariable Long orderId) {
        DeliveryResponse response = trackingService.cancelDelivery(orderId);
        return ResponseEntity.ok(ApiResponse.success("Delivery cancelled", response));
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Tracking service is running"));
    }
}