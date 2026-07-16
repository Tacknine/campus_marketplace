package com.campus.marketplace.order.entity;

public enum OrderStatus {
    CREATED,
    ACCEPTED,
    STOCK_REDUCED,
    STOCK_REDUCTION_FAILED,
    DELIVERING,
    COMPLETED,
    CANCELLED,
    REJECTED,
    PAYMENT_COMPLETED
}
