package com.campus.marketplace.payment.event;

public class PaymentCompletedEvent {
    private Long orderId;
    private String status = "PAYMENT_COMPLETED";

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
