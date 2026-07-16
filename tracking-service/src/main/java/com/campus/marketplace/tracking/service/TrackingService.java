package com.campus.marketplace.tracking.service;

import com.campus.marketplace.tracking.dto.DeliveryResponse;
import com.campus.marketplace.tracking.dto.LocationUpdateRequest;
import com.campus.marketplace.tracking.dto.StartDeliveryRequest;

import java.util.List;

public interface TrackingService {
    DeliveryResponse startDelivery(StartDeliveryRequest request);
    DeliveryResponse updateLocation(LocationUpdateRequest request);
    DeliveryResponse getLiveTracking(Long orderId);
    DeliveryResponse getDeliveryById(Long id);
    DeliveryResponse getDeliveryByOrderId(Long orderId);
    List<DeliveryResponse> getDeliveriesByDriver(Long driverId);
    List<DeliveryResponse> getActiveDeliveries();
    DeliveryResponse completeDelivery(Long orderId);
    DeliveryResponse cancelDelivery(Long orderId);
    List<DeliveryResponse> getBuyerDeliveries(Long buyerId);
}