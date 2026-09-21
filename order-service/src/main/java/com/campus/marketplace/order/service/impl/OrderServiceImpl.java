package com.campus.marketplace.order.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.campus.marketplace.order.dto.request.CreateOrderRequest;
import com.campus.marketplace.order.dto.request.OrderItemRequest;
import com.campus.marketplace.order.dto.request.StockAdjustmentRequest;
import com.campus.marketplace.order.dto.response.OrderResponse;
import com.campus.marketplace.order.dto.response.OrderSummaryResponse;
import com.campus.marketplace.order.entity.Order;
import com.campus.marketplace.order.entity.OrderItem;
import com.campus.marketplace.order.entity.OrderStatus;
import com.campus.marketplace.order.event.OrderEvent;
import com.campus.marketplace.order.event.producer.OrderEventProducer;
import com.campus.marketplace.order.mapper.OrderMapper;
import com.campus.marketplace.order.repository.OrderRepository;
import com.campus.marketplace.order.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    private final RestTemplate restTemplate;

    @Value("${product.service.url:http://product-service:8082/api/products}")
    private String productServiceUrl;

    @Value("${payment.service.url:http://payment-service:8084}")
    private String paymentServiceUrl;

    @Value("${user.service.url:http://auth-service:8081}")
    private String userServiceUrl;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderMapper::toOrderResponse)
                .collect(Collectors.toList());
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
        publishOrderEvent(saved, "ORDER_CREATED");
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

        publishOrderEvent(saved, "ORDER_ACCEPTED");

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

        publishOrderEvent(saved, "ORDER_REJECTED");
        return OrderMapper.toOrderResponse(saved);
    }

    @Override
    public OrderSummaryResponse getOrderSummary(Long orderId) {
        Order order = findOrder(orderId);

        List<OrderSummaryResponse.OrderItemSummary> items = order.getItems().stream()
                .map(item -> OrderSummaryResponse.OrderItemSummary.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        OrderSummaryResponse.PaymentSummary paymentSummary =
                getPaymentSummary(orderId, order.getTotalPrice(), order.getStatus());

        OrderSummaryResponse.BuyerSummary buyer = OrderSummaryResponse.BuyerSummary.builder()
                .id(order.getBuyerId())
                .phone(order.getContactPhone())
                .build();

        OrderSummaryResponse.SellerSummary seller = OrderSummaryResponse.SellerSummary.builder()
                .id(order.getSellerId())
                .build();

        return OrderSummaryResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus().name())
                .totalPrice(order.getTotalPrice())
                .deliveryAddress(order.getDeliveryAddress())
                .contactPhone(order.getContactPhone())
                .items(items)
                .payment(paymentSummary)
                .buyer(buyer)
                .seller(seller)
                .createdAt(order.getCreatedAt().toString())
                .updatedAt(order.getUpdatedAt().toString())
                .build();
    }

    private OrderSummaryResponse.PaymentSummary getPaymentSummary(
            Long orderId,
            BigDecimal orderTotal,
            OrderStatus orderStatus
    ) {
        try {
            PaymentApiResponse response = restTemplate.getForObject(
                    paymentServiceUrl + "/api/payments/order/" + orderId,
                    PaymentApiResponse.class
            );
            if (response == null || response.getData() == null) {
                throw new IllegalStateException("Payment service returned no data for order " + orderId);
            }

            PaymentApiResponse.PaymentData payment = response.getData();
            return OrderSummaryResponse.PaymentSummary.builder()
                    .method(payment.getMethod())
                    .status(payment.getStatus())
                    .amount(payment.getAmount())
                    .transactionId(payment.getTransactionReference())
                    .build();
        } catch (HttpClientErrorException.NotFound e) {
            return paymentFallback(orderTotal, orderStatus);
        } catch (RestClientException e) {
            logger.warn("Unable to load payment details for order {}: {}", orderId, e.getMessage());
            return paymentFallback(orderTotal, orderStatus);
        }
    }

    private OrderSummaryResponse.PaymentSummary paymentFallback(
            BigDecimal orderTotal,
            OrderStatus orderStatus
    ) {
        boolean completed = OrderStatus.PAYMENT_COMPLETED.equals(orderStatus);
        return OrderSummaryResponse.PaymentSummary.builder()
                .method(completed ? "RECORDED" : "NOT_STARTED")
                .status(completed ? "COMPLETED" : "PENDING")
                .amount(orderTotal)
                .build();
    }

    private static class PaymentApiResponse {
        private PaymentData data;

        public PaymentData getData() { return data; }
        public void setData(PaymentData data) { this.data = data; }

        private static class PaymentData {
            private BigDecimal amount;
            private String status;
            private String method;
            private String transactionReference;

            public BigDecimal getAmount() { return amount; }
            public void setAmount(BigDecimal amount) { this.amount = amount; }
            public String getStatus() { return status; }
            public void setStatus(String status) { this.status = status; }
            public String getMethod() { return method; }
            public void setMethod(String method) { this.method = method; }
            public String getTransactionReference() { return transactionReference; }
            public void setTransactionReference(String transactionReference) {
                this.transactionReference = transactionReference;
            }
        }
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

        publishOrderEvent(saved, "ORDER_DELIVERED");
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

        publishOrderEvent(saved, "ORDER_COMPLETED");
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

        if (order.getStatus() == OrderStatus.ACCEPTED) {
            for (OrderItem item : order.getItems()) {
                increaseProductStock(item.getProductId(), item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        publishOrderEvent(saved, "ORDER_CANCELLED");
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

    private void decreaseProductStock(Long productId, Integer quantity) {
        try {
            String url = productServiceUrl + "/" + productId + "/stock";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-User-Role", "ROLE_SELLER");
            headers.set("X-User-Id", "4");

            StockAdjustmentRequest request = new StockAdjustmentRequest();
            request.setQuantity(quantity);
            request.setType("OUT");
            request.setReason("Order accepted - stock reserved");

            HttpEntity<StockAdjustmentRequest> entity = new HttpEntity<>(request, headers);
            restTemplate.postForObject(url, entity, Object.class);
            logger.info("✅ Stock decreased for product: {}, quantity: {}", productId, quantity);
        } catch (Exception e) {
            logger.error("❌ Failed to decrease stock: {}", e.getMessage(), e);
        }
    }

    private void increaseProductStock(Long productId, Integer quantity) {
        try {
            String url = productServiceUrl + "/" + productId + "/stock";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-User-Role", "ROLE_SELLER");
            headers.set("X-User-Id", "4");

            StockAdjustmentRequest request = new StockAdjustmentRequest();
            request.setQuantity(quantity);
            request.setType("IN");
            request.setReason("Order cancelled - stock restored");

            HttpEntity<StockAdjustmentRequest> entity = new HttpEntity<>(request, headers);
            restTemplate.postForObject(url, entity, Object.class);
            logger.info("✅ Stock restored for product: {}, quantity: {}", productId, quantity);
        } catch (Exception e) {
            logger.error("❌ Failed to restore stock: {}", e.getMessage(), e);
        }
    }

    // ================== PUBLISH EVENT ==================
    private void publishOrderEvent(Order order, String eventType) {
        List<OrderEvent.OrderItemDto> items = order.getItems().stream()
                .map(item -> new OrderEvent.OrderItemDto(
                        item.getProductId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity()))
                .collect(Collectors.toList());

        String buyerEmail  = fetchUserEmail(order.getBuyerId());
        String sellerEmail = fetchUserEmail(order.getSellerId());

        OrderEvent event = new OrderEvent(
                eventType,
                order.getId(),
                order.getBuyerId(),
                order.getSellerId(),
                buyerEmail,
                sellerEmail,
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getDeliveryAddress(),
                order.getContactPhone(),
                items
        );

        logger.info("📤 Publishing event: type={}, orderId={}, buyerEmail={}, sellerEmail={}",
                eventType, order.getId(), buyerEmail, sellerEmail);

        orderEventProducer.sendOrderEvent(event);
    }

    private String fetchUserEmail(Long userId) {
        if (userId == null) return null;
        try {
            return restTemplate.getForObject(
                    userServiceUrl + "/api/users/" + userId + "/email",
                    String.class);
        } catch (Exception e) {
            logger.warn("⚠️ Failed to fetch email for user {}: {}", userId, e.getMessage());
            return null;
        }
    }
}