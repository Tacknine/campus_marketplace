package com.campus.marketplace.order.dto.request;

public class StockAdjustmentRequest {
    private Integer quantity;
    private String type;  // "IN" or "OUT"
    private String reason;

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}