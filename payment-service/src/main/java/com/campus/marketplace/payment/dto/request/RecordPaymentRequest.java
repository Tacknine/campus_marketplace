package com.campus.marketplace.payment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class RecordPaymentRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "Payment method is required")
    private String method;

    private String transactionReference;

    // Add phoneNumber for M-Pesa
    private String phoneNumber;  // <--- HAPA NYONGEZA

    public RecordPaymentRequest() {
    }

    public RecordPaymentRequest(Long orderId, BigDecimal amount, String method, String transactionReference, String phoneNumber) {
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.transactionReference = transactionReference;
        this.phoneNumber = phoneNumber;
    }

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

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getPhoneNumber() {  // <--- HAPA GETTER
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {  // <--- HAPA SETTER
        this.phoneNumber = phoneNumber;
    }
}