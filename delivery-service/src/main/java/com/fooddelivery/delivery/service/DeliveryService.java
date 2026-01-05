package com.fooddelivery.delivery.service;

import com.fooddelivery.delivery.dto.DeliveryRequest;
import com.fooddelivery.delivery.dto.UpdateLocationRequest;
import com.fooddelivery.delivery.exception.ResourceNotFoundException;
import com.fooddelivery.delivery.model.Delivery;
import com.fooddelivery.delivery.model.DeliveryStatus;
import com.fooddelivery.delivery.model.Driver;
import com.fooddelivery.delivery.model.DriverStatus;
import com.fooddelivery.delivery.repository.DeliveryRepository;
import com.fooddelivery.delivery.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DriverRepository driverRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public Delivery createDelivery(DeliveryRequest request) {
        log.info("Creating delivery for order: {}", request.getOrderId());

        Delivery delivery = new Delivery();
        delivery.setOrderId(request.getOrderId());
        delivery.setPickupAddress(request.getPickupAddress());
        delivery.setDeliveryAddress(request.getDeliveryAddress());
        delivery.setStatus(DeliveryStatus.PENDING);

        Delivery savedDelivery = deliveryRepository.save(delivery);

        // Auto-assign a driver if available
        assignDriverToDelivery(savedDelivery.getId());

        return savedDelivery;
    }

    @Transactional
    public void assignDriverToDelivery(Long deliveryId) {
        java.util.Objects.requireNonNull(deliveryId, "deliveryId must not be null");
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "id", deliveryId));

        if (delivery.getDriver() != null) {
            return;
        }

        List<Driver> availableDrivers = driverRepository.findByStatus(DriverStatus.AVAILABLE);
        if (availableDrivers.isEmpty()) {
            log.warn("No available drivers for delivery: {}", deliveryId);
            return;
        }

        Driver driver = availableDrivers.get(0); // Simple selection
        driver.setStatus(DriverStatus.BUSY);
        driverRepository.save(driver);

        delivery.setDriver(driver);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(LocalDateTime.now());
        deliveryRepository.save(delivery);

        log.info("Driver {} assigned to delivery {}", driver.getId(), deliveryId);

        // Publish status update
        String orderId = delivery.getOrderId() != null ? String.valueOf(delivery.getOrderId()) : "unknown";
        kafkaTemplate.send("delivery-status", java.util.Objects.requireNonNull(orderId), delivery);
    }

    public Delivery updateDeliveryStatus(Long deliveryId, DeliveryStatus status) {
        java.util.Objects.requireNonNull(deliveryId, "deliveryId must not be null");
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "id", deliveryId));

        delivery.setStatus(status);
        if (status == DeliveryStatus.PICKED_UP) {
            delivery.setPickedUpAt(LocalDateTime.now());
        } else if (status == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());
            if (delivery.getDriver() != null) {
                Driver driver = delivery.getDriver();
                driver.setStatus(DriverStatus.AVAILABLE);
                driverRepository.save(driver);
            }
        }

        Delivery updatedDelivery = deliveryRepository.save(delivery);
        String orderId = delivery.getOrderId() != null ? String.valueOf(delivery.getOrderId()) : "unknown";
        kafkaTemplate.send("delivery-status", java.util.Objects.requireNonNull(orderId), updatedDelivery);
        return updatedDelivery;
    }

    @Transactional
    public void updateDriverLocation(Long driverId, UpdateLocationRequest request) {
        java.util.Objects.requireNonNull(driverId, "driverId must not be null");
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", "id", driverId));

        driver.setCurrentLatitude(request.getLatitude());
        driver.setCurrentLongitude(request.getLongitude());
        driverRepository.save(driver);

        log.debug("Location updated for driver {}: {}, {}", driverId, request.getLatitude(), request.getLongitude());

        // In a real app, we might push this to WebSockets or a real-time tracking
        // service
    }

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public Delivery getDeliveryByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", "orderId", orderId));
    }

    @KafkaListener(topics = "order-confirmed", groupId = "delivery-group")
    public void handleOrderConfirmed(Object order) {
        log.info("Order confirmed event received. Implementation for auto-delivery creation would go here.");
        // In a real implementation, we would extract orderId, pickupAddress
        // (restaurant) and deliveryAddress (user address)
        // For now, this is a placeholder to show event consumption.
    }
}
