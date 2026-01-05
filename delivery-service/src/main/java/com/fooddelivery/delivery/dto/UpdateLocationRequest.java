package com.fooddelivery.delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request object for updating driver's real-time location")
public class UpdateLocationRequest {
    @Schema(description = "Current latitude coordinate", example = "37.7749")
    private String latitude;

    @Schema(description = "Current longitude coordinate", example = "-122.4194")
    private String longitude;
}
