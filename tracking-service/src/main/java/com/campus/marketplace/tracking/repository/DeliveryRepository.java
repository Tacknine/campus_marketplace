package com.campus.marketplace.tracking.repository;

import com.campus.marketplace.tracking.entity.Delivery;
import com.campus.marketplace.tracking.entity.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByDriverId(Long driverId);
    List<Delivery> findByStatusIn(List<DeliveryStatus> statuses);
    List<Delivery> findByStatus(DeliveryStatus status);
    List<Delivery> findByBuyerId(Long buyerId);
}