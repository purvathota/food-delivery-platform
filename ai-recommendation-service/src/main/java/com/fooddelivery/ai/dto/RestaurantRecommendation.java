package com.fooddelivery.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Personalized restaurant recommendation with relevance score")
public class RestaurantRecommendation {
    @Schema(description = "Unique ID of the recommended restaurant", example = "1")
    private Long restaurantId;

    @Schema(description = "Name of the restaurant")
    private String restaurantName;

    @Schema(description = "Recommendation confidence score (higher is better)", example = "0.95")
    private Double score;

    @Schema(description = "Human-readable reason for this recommendation", example = "Because you like Italian food")
    private String reason;

    @Schema(description = "Estimated delivery time from this restaurant in minutes")
    private Integer estimatedDeliveryTime;

    @Schema(description = "Distance to the restaurant in kilometers")
    private Double distance;
}
