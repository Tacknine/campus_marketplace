package com.campus.marketplace.product.event;

public class StockReducedEvent {
    private Long orderId;

    public StockReducedEvent() {
    }

    public StockReducedEvent(Long orderId) {
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
