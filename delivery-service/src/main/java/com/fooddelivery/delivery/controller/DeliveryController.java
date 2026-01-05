package com.fooddelivery.delivery.controller;

import com.fooddelivery.delivery.dto.DeliveryRequest;
import com.fooddelivery.delivery.dto.UpdateLocationRequest;
import com.fooddelivery.delivery.model.Delivery;
import com.fooddelivery.delivery.model.DeliveryStatus;
import com.fooddelivery.delivery.model.Driver;
import com.fooddelivery.delivery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
@Tag(name = "Delivery Management", description = "APIs for delivery lifecycle, driver assignments, and tracking")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(summary = "Create a new delivery", description = "Initializes a delivery request for a confirmed order.")
    @PostMapping
    public ResponseEntity<Delivery> createDelivery(@RequestBody DeliveryRequest request) {
        return ResponseEntity.ok(deliveryService.createDelivery(request));
    }

    @Operation(summary = "Update delivery status", description = "Manually updates the status of a delivery (e.g., PICKED_UP, DELIVERED).")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Delivery> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "The new status for the delivery") @RequestParam DeliveryStatus status) {
        return ResponseEntity.ok(deliveryService.updateDeliveryStatus(id, status));
    }

    @Operation(summary = "Update driver location", description = "Updates the GPS coordinates for a specific driver.")
    @PatchMapping("/driver/{driverId}/location")
    public ResponseEntity<Void> updateLocation(
            @PathVariable Long driverId,
            @RequestBody UpdateLocationRequest request) {
        deliveryService.updateDriverLocation(driverId, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get delivery by order ID", description = "Finds delivery details associated with a specific order.")
    @ApiResponse(responseCode = "200", description = "Delivery found")
    @ApiResponse(responseCode = "404", description = "Delivery not found")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Delivery> getDeliveryByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.getDeliveryByOrderId(orderId));
    }

    @Operation(summary = "Get all deliveries", description = "Retrieves a comprehensive list of all active and past deliveries.")
    @GetMapping
    public ResponseEntity<List<Delivery>> getAllDeliveries() {
        return ResponseEntity.ok(deliveryService.getAllDeliveries());
    }

    @Operation(summary = "Get all drivers", description = "Retrieves a list of all registered drivers on the platform.")
    @GetMapping("/drivers")
    public ResponseEntity<List<Driver>> getAllDrivers() {
        return ResponseEntity.ok(deliveryService.getAllDrivers());
    }
}
