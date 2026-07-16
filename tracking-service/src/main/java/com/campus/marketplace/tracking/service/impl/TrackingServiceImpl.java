package com.campus.marketplace.tracking.service.impl;

import com.campus.marketplace.tracking.dto.*;
import com.campus.marketplace.tracking.entity.Delivery;
import com.campus.marketplace.tracking.entity.DeliveryStatus;
import com.campus.marketplace.tracking.repository.DeliveryRepository;
import com.campus.marketplace.tracking.service.GoogleMapsService;
import com.campus.marketplace.tracking.service.TrackingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrackingServiceImpl implements TrackingService {

    private final DeliveryRepository deliveryRepository;
    private final GoogleMapsService googleMapsService;

    public TrackingServiceImpl(DeliveryRepository deliveryRepository, GoogleMapsService googleMapsService) {
        this.deliveryRepository = deliveryRepository;
        this.googleMapsService = googleMapsService;
    }

    @Override
    @Transactional
    public DeliveryResponse startDelivery(StartDeliveryRequest request) {
        if (deliveryRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException("Delivery already started for this order");
        }

        Delivery delivery = new Delivery();
        delivery.setOrderId(request.getOrderId());
        delivery.setBuyerId(request.getBuyerId());
        delivery.setSellerId(request.getSellerId());
        delivery.setDriverId(request.getDriverId());
        delivery.setDriverName(request.getDriverName());
        delivery.setDriverPhone(request.getDriverPhone());
        delivery.setPickupAddress(request.getPickupAddress());
        delivery.setDeliveryAddress(request.getDeliveryAddress());
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(45));

        Delivery saved = deliveryRepository.save(delivery);

        // Get initial route and ETA
        updateRouteAndETA(saved);

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public DeliveryResponse updateLocation(LocationUpdateRequest request) {
        Delivery delivery = deliveryRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Delivery not found for order: " + request.getOrderId()));

        delivery.setCurrentLatitude(request.getLatitude());
        delivery.setCurrentLongitude(request.getLongitude());
        delivery.setCurrentLocationText(request.getLocationText());

        if (delivery.getStatus() == DeliveryStatus.ASSIGNED && request.getLatitude() != null) {
            delivery.setStatus(DeliveryStatus.IN_TRANSIT);
            delivery.setPickupTime(LocalDateTime.now());
        }

        Delivery saved = deliveryRepository.save(delivery);

        // Update route and ETA based on new location
        updateRouteAndETA(saved);

        return mapToResponse(saved);
    }

    private void updateRouteAndETA(Delivery delivery) {
        if (delivery.getCurrentLatitude() == null || delivery.getCurrentLongitude() == null) {
            return;
        }

        String origin = delivery.getCurrentLatitude() + "," + delivery.getCurrentLongitude();
        String destination = delivery.getDeliveryAddress();

        // Get distance and ETA from Google Maps
        DistanceMatrixResponse distanceMatrix = googleMapsService.getDistanceAndETA(origin, destination);
        if (distanceMatrix != null && distanceMatrix.getRows() != null && !distanceMatrix.getRows().isEmpty()) {
            DistanceMatrixResponse.Element element = distanceMatrix.getRows().get(0).getElements().get(0);
            if (element.getStatus().equals("OK")) {
                delivery.setDistanceRemaining((double) element.getDistance().getValue());
                delivery.setEtaMinutes(element.getDuration().getValue() / 60);
            }
        }

        // Get polyline for route visualization
        DirectionsResponse directions = googleMapsService.getDirections(origin, destination);
        if (directions != null && directions.getRoutes() != null && !directions.getRoutes().isEmpty()) {
            delivery.setPolyline(directions.getRoutes().get(0).getOverviewPolyline().getPoints());
        }

        deliveryRepository.save(delivery);
    }

    @Override
    public DeliveryResponse getLiveTracking(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No active delivery for order: " + orderId));

        DeliveryResponse response = mapToResponse(delivery);

        // Get fresh ETA and distance from Google Maps
        if (delivery.getCurrentLatitude() != null && delivery.getCurrentLongitude() != null) {
            String origin = delivery.getCurrentLatitude() + "," + delivery.getCurrentLongitude();
            String destination = delivery.getDeliveryAddress();

            DistanceMatrixResponse distanceMatrix = googleMapsService.getDistanceAndETA(origin, destination);
            if (distanceMatrix != null && distanceMatrix.getRows() != null && !distanceMatrix.getRows().isEmpty()) {
                DistanceMatrixResponse.Element element = distanceMatrix.getRows().get(0).getElements().get(0);
                if (element.getStatus().equals("OK")) {
                    response.setDistanceRemaining(element.getDistance().getText());
                    response.setEta(element.getDuration().getText());
                }
            }

            // Get updated polyline
            DirectionsResponse directions = googleMapsService.getDirections(origin, destination);
            if (directions != null && directions.getRoutes() != null && !directions.getRoutes().isEmpty()) {
                response.setPolyline(directions.getRoutes().get(0).getOverviewPolyline().getPoints());
            }
        }

        return response;
    }

    @Override
    public DeliveryResponse getDeliveryById(Long id) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Delivery not found: " + id));
        return mapToResponse(delivery);
    }

    @Override
    public DeliveryResponse getDeliveryByOrderId(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Delivery not found for order: " + orderId));
        return mapToResponse(delivery);
    }

    @Override
    public List<DeliveryResponse> getDeliveriesByDriver(Long driverId) {
        return deliveryRepository.findByDriverId(driverId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<DeliveryResponse> getActiveDeliveries() {
        return deliveryRepository.findByStatusIn(List.of(DeliveryStatus.ASSIGNED, DeliveryStatus.IN_TRANSIT, DeliveryStatus.PICKED_UP))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<DeliveryResponse> getBuyerDeliveries(Long buyerId) {
        return deliveryRepository.findByBuyerId(buyerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeliveryResponse completeDelivery(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Delivery not found for order: " + orderId));

        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setActualDeliveryTime(LocalDateTime.now());
        delivery.setDistanceRemaining(0.0);
        delivery.setEtaMinutes(0);

        Delivery saved = deliveryRepository.save(delivery);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public DeliveryResponse cancelDelivery(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Delivery not found for order: " + orderId));

        delivery.setStatus(DeliveryStatus.CANCELLED);

        Delivery saved = deliveryRepository.save(delivery);
        return mapToResponse(saved);
    }

    private DeliveryResponse mapToResponse(Delivery delivery) {
        DeliveryResponse response = new DeliveryResponse();
        response.setId(delivery.getId());
        response.setOrderId(delivery.getOrderId());
        response.setBuyerId(delivery.getBuyerId());
        response.setSellerId(delivery.getSellerId());
        response.setDriverId(delivery.getDriverId());
        response.setDriverName(delivery.getDriverName());
        response.setDriverPhone(delivery.getDriverPhone());
        response.setStatus(delivery.getStatus().name());
        response.setPickupAddress(delivery.getPickupAddress());
        response.setDeliveryAddress(delivery.getDeliveryAddress());
        response.setCurrentLatitude(delivery.getCurrentLatitude());
        response.setCurrentLongitude(delivery.getCurrentLongitude());
        response.setCurrentLocationText(delivery.getCurrentLocationText());
        response.setEstimatedDeliveryTime(delivery.getEstimatedDeliveryTime());
        response.setActualDeliveryTime(delivery.getActualDeliveryTime());
        response.setCreatedAt(delivery.getCreatedAt());
        response.setPolyline(delivery.getPolyline());

        if (delivery.getDistanceRemaining() != null) {
            response.setDistanceRemaining(formatDistance(delivery.getDistanceRemaining()));
        }
        if (delivery.getEtaMinutes() != null) {
            response.setEta(formatEta(delivery.getEtaMinutes()));
        }

        return response;
    }

    private String formatDistance(double meters) {
        if (meters < 1000) {
            return (int) meters + " m";
        } else {
            return String.format("%.1f km", meters / 1000);
        }
    }

    private String formatEta(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        } else {
            int hours = minutes / 60;
            int mins = minutes % 60;
            return hours + " hr " + mins + " min";
        }
    }
}