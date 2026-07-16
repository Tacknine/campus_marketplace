package com.campus.marketplace.order.service.impl;

import com.campus.marketplace.order.dto.request.CreateOrderRequest;
import com.campus.marketplace.order.dto.request.OrderItemRequest;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.entity.Order;
import com.campus.marketplace.order.entity.OrderItem;
import com.campus.marketplace.order.entity.OrderStatus;
import com.campus.marketplace.order.event.OrderEvent;
import com.campus.marketplace.order.event.producer.OrderEventProducer;
import com.campus.marketplace.order.mapper.OrderMapper;
import com.campus.marketplace.order.repository.OrderRepository;
import com.campus.marketplace.order.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import com.campus.marketplace.order.dto.request.StockAdjustmentRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    private final RestTemplate restTemplate;

    // Product Service URL for stock management
    private static final String PRODUCT_SERVICE_URL = "http://localhost:9096/api/products";

    public OrderServiceImpl(OrderRepository orderRepository, OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
        this.restTemplate = new RestTemplate();
    }

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, Long buyerId) {
        Order order = new Order();
        order.setBuyerId(buyerId);
        order.setSellerId(request.getSellerId());
        order.setStatus(OrderStatus.CREATED);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setContactPhone(request.getContactPhone());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest req : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setProductId(req.getProductId());
            item.setProductName(req.getProductName());
            item.setPrice(req.getPrice());
            item.setQuantity(req.getQuantity());
            item.setOrder(order);
            items.add(item);

            BigDecimal itemTotal = req.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));
            total = total.add(itemTotal);
        }
        order.setItems(items);
        order.setTotalPrice(total);

        Order saved = orderRepository.save(order);

        // Publish Order CREATED Event
        publishOrderEvent(saved);

        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse acceptOrder(Long orderId, Long sellerId) {
        Order order = findOrder(orderId);
        validateSeller(order, sellerId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Cannot accept order in status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.ACCEPTED);
        Order saved = orderRepository.save(order);

        // Publish ORDER_ACCEPTED Event (triggers Product stock reduction)
        publishOrderEvent(saved);

        // ✅ Reduce stock in product service
        for (OrderItem item : order.getItems()) {
            decreaseProductStock(item.getProductId(), item.getQuantity());
        }

        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse rejectOrder(Long orderId, Long sellerId) {
        Order order = findOrder(orderId);
        validateSeller(order, sellerId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Cannot reject order in status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.REJECTED);
        Order saved = orderRepository.save(order);

        publishOrderEvent(saved);
        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse startDelivery(Long orderId, Long sellerId) {
        Order order = findOrder(orderId);
        validateSeller(order, sellerId);

        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new RuntimeException("Cannot deliver order before stock is reduced. Status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.DELIVERING);
        Order saved = orderRepository.save(order);

        // Publish ORDER_DELIVERING event
        publishOrderEvent(saved);

        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse completeOrder(Long orderId, Long sellerId) {
        Order order = findOrder(orderId);
        validateSeller(order, sellerId);

        if (order.getStatus() != OrderStatus.DELIVERING) {
            throw new RuntimeException("Cannot complete order if it is not delivering. Status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.COMPLETED);
        Order saved = orderRepository.save(order);

        // Publish ORDER_COMPLETED event
        publishOrderEvent(saved);

        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        Order order = findOrder(orderId);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new RuntimeException("Unauthorized cancellation request");
        }

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.DELIVERING) {
            throw new RuntimeException("Cannot cancel order which is in delivery or completed.");
        }

        // ✅ RESTORE STOCK if order was already accepted (stock already deducted)
        if (order.getStatus() == OrderStatus.ACCEPTED) {
            for (OrderItem item : order.getItems()) {
                increaseProductStock(item.getProductId(), item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        publishOrderEvent(saved);
        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    public List<OrderResponse> getOrdersByBuyer(Long buyerId) {
        return orderRepository.findByBuyerId(buyerId).stream()
                .map(OrderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getOrdersBySeller(Long sellerId) {
        return orderRepository.findBySellerId(sellerId).stream()
                .map(OrderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        return OrderMapper.toOrderResponse(findOrder(orderId));
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = findOrder(orderId);
        order.setStatus(status);
        orderRepository.save(order);
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
    }

    private void validateSeller(Order order, Long sellerId) {
        if (!order.getSellerId().equals(sellerId)) {
            throw new RuntimeException("Seller ID does not match the order owner");
        }
    }

    // ✅ Helper method to decrease stock (when order is accepted)
    private void decreaseProductStock(Long productId, Integer quantity) {
        try {
            String url = PRODUCT_SERVICE_URL + "/" + productId + "/stock";
            StockAdjustmentRequest request = new StockAdjustmentRequest();
            request.setQuantity(quantity);
            request.setType("OUT");
            request.setReason("Order accepted - stock reserved");

            restTemplate.postForObject(url, request, Object.class);
            System.out.println("Stock decreased for product: " + productId + ", quantity: " + quantity);
        } catch (Exception e) {
            System.err.println("Failed to decrease stock: " + e.getMessage());
        }
    }

    // ✅ Helper method to increase stock (when order is cancelled/rejected)
    private void increaseProductStock(Long productId, Integer quantity) {
        try {
            String url = PRODUCT_SERVICE_URL + "/" + productId + "/stock";
            StockAdjustmentRequest request = new StockAdjustmentRequest();
            request.setQuantity(quantity);
            request.setType("IN");
            request.setReason("Order cancelled - stock restored");

            restTemplate.postForObject(url, request, Object.class);
            System.out.println("Stock restored for product: " + productId + ", quantity: " + quantity);
        } catch (Exception e) {
            System.err.println("Failed to restore stock: " + e.getMessage());
        }
    }

    private void publishOrderEvent(Order order) {
        List<OrderEvent.OrderItemDto> items = order.getItems().stream()
                .map(item -> new OrderEvent.OrderItemDto(item.getProductId(), item.getQuantity()))
                .collect(Collectors.toList());

        OrderEvent event = new OrderEvent(
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                order.getStatus().name(),
                order.getTotalPrice(),
                items
        );
        orderEventProducer.sendOrderEvent(event);
    }
}