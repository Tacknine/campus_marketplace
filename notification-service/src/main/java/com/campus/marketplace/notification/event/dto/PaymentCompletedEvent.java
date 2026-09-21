package com.campus.marketplace.notification.event.dto;

public class PaymentCompletedEvent {
    private Long orderId;
    private String status;

    public PaymentCompletedEvent() {
    }

    public PaymentCompletedEvent(Long orderId) {
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}