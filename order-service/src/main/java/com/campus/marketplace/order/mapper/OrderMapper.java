package com.campus.marketplace.order.mapper;

import com.campus.marketplace.order.dto.response.OrderItemResponse;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.entity.Order;
import com.campus.marketplace.order.entity.OrderItem;

import java.util.ArrayList;
import java.util.List;

public class OrderMapper {

    public static OrderResponse toOrderResponse(Order order) {
        if (order == null) {
            return null;
        }

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                itemResponses.add(toOrderItemResponse(item));
            }
        }

        return new OrderResponse(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getDeliveryAddress(),
                order.getContactPhone(),
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    public static OrderItemResponse toOrderItemResponse(OrderItem item) {
        if (item == null) {
            return null;
        }
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getPrice(),
                item.getQuantity()
        );
    }
}
