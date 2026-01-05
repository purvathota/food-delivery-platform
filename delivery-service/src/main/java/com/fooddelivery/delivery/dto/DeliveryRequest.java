package com.fooddelivery.delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request object for creating a delivery for an order")
public class DeliveryRequest {
    @Schema(description = "Unique ID of the order to deliver", example = "1")
    private Long orderId;

    @Schema(description = "Address where the food will be picked up from")
    private String pickupAddress;

    @Schema(description = "Final customer delivery address")
    private String deliveryAddress;
}
