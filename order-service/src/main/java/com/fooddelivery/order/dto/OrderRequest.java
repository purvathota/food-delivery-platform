package com.fooddelivery.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for creating a new order")
public class OrderRequest {
    @Schema(description = "The street address where the order should be delivered")
    private String deliveryAddress;

    @Schema(description = "Any specific delivery or food preparation notes")
    private String specialInstructions;

    @Schema(description = "ID of the selected payment method")
    private Long paymentMethodId;
}
