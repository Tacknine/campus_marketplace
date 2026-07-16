package com.campus.marketplace.order.controller;

import com.campus.marketplace.order.dto.request.CreateOrderRequest;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.service.OrderService;
import com.campus.marketplace.order.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("X-User-Id") Long buyerId) {
        OrderResponse response = orderService.createOrder(request, buyerId);
        return ResponseEntity.ok(ApiResponse.success("Order created successfully", response));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<OrderResponse>> acceptOrder(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long sellerId) {
        OrderResponse response = orderService.acceptOrder(id, sellerId);
        return ResponseEntity.ok(ApiResponse.success("Order accepted successfully", response));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<OrderResponse>> rejectOrder(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long sellerId) {
        OrderResponse response = orderService.rejectOrder(id, sellerId);
        return ResponseEntity.ok(ApiResponse.success("Order rejected successfully", response));
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<ApiResponse<OrderResponse>> startDelivery(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long sellerId) {
        OrderResponse response = orderService.startDelivery(id, sellerId);
        return ResponseEntity.ok(ApiResponse.success("Delivery started successfully", response));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<OrderResponse>> completeOrder(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long sellerId) {
        OrderResponse response = orderService.completeOrder(id, sellerId);
        return ResponseEntity.ok(ApiResponse.success("Order delivery marked as completed", response));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        OrderResponse response = orderService.cancelOrder(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/buyer")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getBuyerOrders(@RequestHeader("X-User-Id") Long buyerId) {
        List<OrderResponse> response = orderService.getOrdersByBuyer(buyerId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/seller")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getSellerOrders(@RequestHeader("X-User-Id") Long sellerId) {
        List<OrderResponse> response = orderService.getOrdersBySeller(sellerId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
