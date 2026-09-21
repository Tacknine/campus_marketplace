package com.campus.marketplace.order.event;

import java.math.BigDecimal;
import java.util.List;

public class OrderEvent {

    private String eventType;          // ORDER_CREATED, ORDER_ACCEPTED, ...
    private Long orderId;
    private Long buyerId;
    private Long sellerId;
    private String buyerEmail;         // email ya buyer
    private String sellerEmail;        // email ya seller
    private String status;             // CREATED, ACCEPTED, ...
    private BigDecimal totalPrice;
    private String deliveryAddress;
    private String contactPhone;
    private List<OrderItemDto> items;

    public OrderEvent() {
    }

    public OrderEvent(String eventType,
                      Long orderId,
                      Long buyerId,
                      Long sellerId,
                      String buyerEmail,
                      String sellerEmail,
                      String status,
                      BigDecimal totalPrice,
                      String deliveryAddress,
                      String contactPhone,
                      List<OrderItemDto> items) {
        this.eventType = eventType;
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.buyerEmail = buyerEmail;
        this.sellerEmail = sellerEmail;
        this.status = status;
        this.totalPrice = totalPrice;
        this.deliveryAddress = deliveryAddress;
        this.contactPhone = contactPhone;
        this.items = items;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }

    public String getBuyerEmail() { return buyerEmail; }
    public void setBuyerEmail(String buyerEmail) { this.buyerEmail = buyerEmail; }

    public String getSellerEmail() { return sellerEmail; }
    public void setSellerEmail(String sellerEmail) { this.sellerEmail = sellerEmail; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public List<OrderItemDto> getItems() { return items; }
    public void setItems(List<OrderItemDto> items) { this.items = items; }

    // ================== ITEM DTO ==================
    public static class OrderItemDto {
        private Long productId;
        private String productName;
        private BigDecimal price;
        private Integer quantity;

        public OrderItemDto() {
        }

        public OrderItemDto(Long productId, String productName, BigDecimal price, Integer quantity) {
            this.productId = productId;
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}