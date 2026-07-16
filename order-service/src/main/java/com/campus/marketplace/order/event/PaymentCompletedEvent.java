package com.campus.marketplace.order.event;

import java.math.BigDecimal;

public class PaymentCompletedEvent {
    private Long orderId;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionReference;
    private String status;

    public PaymentCompletedEvent() {}

    public PaymentCompletedEvent(Long orderId) {
        this.orderId = orderId;
        this.status = "COMPLETED";
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}