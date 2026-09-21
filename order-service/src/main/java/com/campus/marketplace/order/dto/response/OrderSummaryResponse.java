package com.campus.marketplace.order.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class OrderSummaryResponse {
    private Long orderId;
    private String status;
    private BigDecimal totalPrice;
    private String deliveryAddress;
    private String contactPhone;
    private List<OrderItemSummary> items;
    private PaymentSummary payment;
    private BuyerSummary buyer;
    private SellerSummary seller;
    private String createdAt;
    private String updatedAt;

    // Constructors
    public OrderSummaryResponse() {}

    public OrderSummaryResponse(Builder builder) {
        this.orderId = builder.orderId;
        this.status = builder.status;
        this.totalPrice = builder.totalPrice;
        this.deliveryAddress = builder.deliveryAddress;
        this.contactPhone = builder.contactPhone;
        this.items = builder.items;
        this.payment = builder.payment;
        this.buyer = builder.buyer;
        this.seller = builder.seller;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public List<OrderItemSummary> getItems() { return items; }
    public void setItems(List<OrderItemSummary> items) { this.items = items; }
    public PaymentSummary getPayment() { return payment; }
    public void setPayment(PaymentSummary payment) { this.payment = payment; }
    public BuyerSummary getBuyer() { return buyer; }
    public void setBuyer(BuyerSummary buyer) { this.buyer = buyer; }
    public SellerSummary getSeller() { return seller; }
    public void setSeller(SellerSummary seller) { this.seller = seller; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long orderId;
        private String status;
        private BigDecimal totalPrice;
        private String deliveryAddress;
        private String contactPhone;
        private List<OrderItemSummary> items;
        private PaymentSummary payment;
        private BuyerSummary buyer;
        private SellerSummary seller;
        private String createdAt;
        private String updatedAt;

        public Builder orderId(Long orderId) { this.orderId = orderId; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder totalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; return this; }
        public Builder deliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; return this; }
        public Builder contactPhone(String contactPhone) { this.contactPhone = contactPhone; return this; }
        public Builder items(List<OrderItemSummary> items) { this.items = items; return this; }
        public Builder payment(PaymentSummary payment) { this.payment = payment; return this; }
        public Builder buyer(BuyerSummary buyer) { this.buyer = buyer; return this; }
        public Builder seller(SellerSummary seller) { this.seller = seller; return this; }
        public Builder createdAt(String createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(String updatedAt) { this.updatedAt = updatedAt; return this; }

        public OrderSummaryResponse build() {
            return new OrderSummaryResponse(this);
        }
    }

    // Inner Classes
    public static class OrderItemSummary {
        private Long id;
        private Long productId;
        private String productName;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
        private String imageUrl;

        public OrderItemSummary() {}
        public OrderItemSummary(Builder builder) {
            this.id = builder.id;
            this.productId = builder.productId;
            this.productName = builder.productName;
            this.price = builder.price;
            this.quantity = builder.quantity;
            this.subtotal = builder.subtotal;
            this.imageUrl = builder.imageUrl;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long id; private Long productId; private String productName;
            private BigDecimal price; private Integer quantity; private BigDecimal subtotal; private String imageUrl;
            public Builder id(Long id) { this.id = id; return this; }
            public Builder productId(Long productId) { this.productId = productId; return this; }
            public Builder productName(String productName) { this.productName = productName; return this; }
            public Builder price(BigDecimal price) { this.price = price; return this; }
            public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
            public Builder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }
            public Builder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
            public OrderItemSummary build() { return new OrderItemSummary(this); }
        }
    }

    public static class PaymentSummary {
        private String method; private String status; private BigDecimal amount;
        private String transactionId; private String phoneNumber;

        public PaymentSummary() {}
        public PaymentSummary(Builder builder) {
            this.method = builder.method; this.status = builder.status;
            this.amount = builder.amount; this.transactionId = builder.transactionId;
            this.phoneNumber = builder.phoneNumber;
        }

        // Getters and Setters
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private String method; private String status; private BigDecimal amount;
            private String transactionId; private String phoneNumber;
            public Builder method(String method) { this.method = method; return this; }
            public Builder status(String status) { this.status = status; return this; }
            public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
            public Builder transactionId(String transactionId) { this.transactionId = transactionId; return this; }
            public Builder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
            public PaymentSummary build() { return new PaymentSummary(this); }
        }
    }

    public static class BuyerSummary {
        private Long id; private String username; private String email;
        private String fullName; private String phone;

        public BuyerSummary() {}
        public BuyerSummary(Builder builder) {
            this.id = builder.id; this.username = builder.username;
            this.email = builder.email; this.fullName = builder.fullName;
            this.phone = builder.phone;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private Long id; private String username; private String email;
            private String fullName; private String phone;
            public Builder id(Long id) { this.id = id; return this; }
            public Builder username(String username) { this.username = username; return this; }
            public Builder email(String email) { this.email = email; return this; }
            public Builder fullName(String fullName) { this.fullName = fullName; return this; }
            public Builder phone(String phone) { this.phone = phone; return this; }
            public BuyerSummary build() { return new BuyerSummary(this); }
        }
    }

    public static class SellerSummary {
        private Long id; private String username; private String email;
        private String fullName; private String phone;

        public SellerSummary() {}
        public SellerSummary(Builder builder) {
            this.id = builder.id; this.username = builder.username;
            this.email = builder.email; this.fullName = builder.fullName;
            this.phone = builder.phone;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private Long id; private String username; private String email;
            private String fullName; private String phone;
            public Builder id(Long id) { this.id = id; return this; }
            public Builder username(String username) { this.username = username; return this; }
            public Builder email(String email) { this.email = email; return this; }
            public Builder fullName(String fullName) { this.fullName = fullName; return this; }
            public Builder phone(String phone) { this.phone = phone; return this; }
            public SellerSummary build() { return new SellerSummary(this); }
        }
    }
}