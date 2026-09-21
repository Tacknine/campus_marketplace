package com.campus.marketplace.order.event;

import java.math.BigDecimal;

public class PaymentCompletedEvent {
    private Long orderId;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionReference;
    private String status;

    // ============================================================
    // CONSTRUCTORS
    // ============================================================
    public PaymentCompletedEvent() {
        this.status = "PAYMENT_COMPLETED";
    }

    public PaymentCompletedEvent(Long orderId) {
        this.orderId = orderId;
        this.status = "PAYMENT_COMPLETED";
    }

    public PaymentCompletedEvent(Long orderId, BigDecimal amount, String paymentMethod, 
                                 String transactionReference, String status) {
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionReference = transactionReference;
        this.status = status != null ? status : "PAYMENT_COMPLETED";
    }

    // ============================================================
    // GETTERS AND SETTERS
    // ============================================================
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // ============================================================
    // TO STRING
    // ============================================================
    @Override
    public String toString() {
        return "PaymentCompletedEvent{" +
                "orderId=" + orderId +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", transactionReference='" + transactionReference + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}