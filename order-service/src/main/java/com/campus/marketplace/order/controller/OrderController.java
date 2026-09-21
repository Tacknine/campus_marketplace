package com.campus.marketplace.order.controller;

import com.campus.marketplace.order.dto.request.CreateOrderRequest;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.dto.response.OrderSummaryResponse;
import com.campus.marketplace.order.service.OrderService;
import com.campus.marketplace.order.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ✅ GET all orders
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        try {
            List<OrderResponse> orders = orderService.getAllOrders();
            return ResponseEntity.ok(ApiResponse.success("Orders fetched successfully", orders));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to fetch orders: " + e.getMessage()));
        }
    }

    // ✅ GET order by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        try {
            OrderResponse response = orderService.getOrderById(id);
            return ResponseEntity.ok(ApiResponse.success("Order found", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Order not found: " + e.getMessage()));
        }
    }

    // ✅ GET order summary for payment
    @GetMapping("/{id}/summary")
    public ResponseEntity<ApiResponse<OrderSummaryResponse>> getOrderSummary(@PathVariable Long id) {
        try {
            OrderSummaryResponse response = orderService.getOrderSummary(id);
            return ResponseEntity.ok(ApiResponse.success("Order summary fetched successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Order summary not found: " + e.getMessage()));
        }
    }

    // ✅ GET orders by buyer
    @GetMapping("/buyer")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getBuyerOrders(
            @RequestHeader(value = "X-User-Id", required = false) Long buyerId) {
        try {
            if (buyerId == null) {
                buyerId = 1L;
            }
            List<OrderResponse> response = orderService.getOrdersByBuyer(buyerId);
            return ResponseEntity.ok(ApiResponse.success("Buyer orders fetched", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to fetch buyer orders: " + e.getMessage()));
        }
    }

    // ✅ GET orders by seller
    @GetMapping("/seller")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getSellerOrders(
            @RequestHeader(value = "X-User-Id", required = false) Long sellerId) {
        try {
            if (sellerId == null) {
                sellerId = 4L;
            }
            List<OrderResponse> response = orderService.getOrdersBySeller(sellerId);
            return ResponseEntity.ok(ApiResponse.success("Seller orders fetched", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to fetch seller orders: " + e.getMessage()));
        }
    }

    // ✅ POST create order
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long buyerId) {
        try {
            if (buyerId == null) {
                buyerId = 1L;
            }
            OrderResponse response = orderService.createOrder(request, buyerId);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to create order: " + e.getMessage()));
        }
    }

    // ✅ POST accept order
    @PostMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<OrderResponse>> acceptOrder(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long sellerId) {
        try {
            if (sellerId == null) {
                sellerId = 4L;
            }
            OrderResponse response = orderService.acceptOrder(id, sellerId);
            return ResponseEntity.ok(ApiResponse.success("Order accepted successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to accept order: " + e.getMessage()));
        }
    }

    // ✅ POST reject order
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<OrderResponse>> rejectOrder(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long sellerId) {
        try {
            if (sellerId == null) {
                sellerId = 4L;
            }
            OrderResponse response = orderService.rejectOrder(id, sellerId);
            return ResponseEntity.ok(ApiResponse.success("Order rejected successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to reject order: " + e.getMessage()));
        }
    }

    // ✅ POST start delivery
    @PostMapping("/{id}/deliver")
    public ResponseEntity<ApiResponse<OrderResponse>> startDelivery(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long sellerId) {
        try {
            if (sellerId == null) {
                sellerId = 4L;
            }
            OrderResponse response = orderService.startDelivery(id, sellerId);
            return ResponseEntity.ok(ApiResponse.success("Delivery started successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to start delivery: " + e.getMessage()));
        }
    }

    // ✅ POST complete order
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<OrderResponse>> completeOrder(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long sellerId) {
        try {
            if (sellerId == null) {
                sellerId = 4L;
            }
            OrderResponse response = orderService.completeOrder(id, sellerId);
            return ResponseEntity.ok(ApiResponse.success("Order completed successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to complete order: " + e.getMessage()));
        }
    }

    // ✅ POST cancel order
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            if (userId == null) {
                userId = 1L;
            }
            OrderResponse response = orderService.cancelOrder(id, userId);
            return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to cancel order: " + e.getMessage()));
        }
    }
}