package com.campus.marketplace.order.service;

import java.util.List;

import com.campus.marketplace.order.dto.request.CreateOrderRequest;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.dto.response.OrderSummaryResponse;
import com.campus.marketplace.order.entity.OrderStatus;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request, Long buyerId);
    OrderResponse acceptOrder(Long orderId, Long sellerId);
    OrderResponse rejectOrder(Long orderId, Long sellerId);
    OrderResponse startDelivery(Long orderId, Long sellerId);
    OrderResponse completeOrder(Long orderId, Long sellerId);
    OrderResponse cancelOrder(Long orderId, Long userId);
    List<OrderResponse> getOrdersByBuyer(Long buyerId);
    List<OrderResponse> getOrdersBySeller(Long sellerId);
    OrderResponse getOrderById(Long orderId);
    void updateOrderStatus(Long orderId, OrderStatus status);
    List<OrderResponse> getAllOrders();
     OrderSummaryResponse getOrderSummary(Long orderId);
}
