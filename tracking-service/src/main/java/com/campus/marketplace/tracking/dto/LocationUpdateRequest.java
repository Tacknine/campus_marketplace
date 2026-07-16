package com.campus.marketplace.tracking.dto;

import jakarta.validation.constraints.NotNull;

public class LocationUpdateRequest {
    @NotNull private Long orderId;
    private Double latitude;
    private Double longitude;
    private String locationText;

    // Getters and Setters
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getLocationText() { return locationText; }
    public void setLocationText(String locationText) { this.locationText = locationText; }
}
