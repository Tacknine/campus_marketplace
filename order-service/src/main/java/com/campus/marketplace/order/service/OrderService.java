package com.campus.marketplace.order.service;

import com.campus.marketplace.order.dto.request.CreateOrderRequest;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.entity.OrderStatus;

import java.util.List;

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
}
