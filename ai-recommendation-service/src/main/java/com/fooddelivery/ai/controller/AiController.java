package com.fooddelivery.ai.controller;

import com.fooddelivery.ai.dto.RestaurantRecommendation;
import com.fooddelivery.ai.service.EtaPredictionService;
import com.fooddelivery.ai.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Tag(name = "AI & Recommendations", description = "APIs for personalized recommendations, ETA predictions, and distance calculations")
public class AiController {

    private final RecommendationService recommendationService;
    private final EtaPredictionService etaPredictionService;

    @Operation(summary = "Get user recommendations", description = "Uses AI models to suggest restaurants based on user profile and preferences.")
    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<List<RestaurantRecommendation>> getRecommendations(@PathVariable Long userId) {
        return ResponseEntity.ok(recommendationService.getRecommendationsForUser(userId));
    }

    @Operation(summary = "Predict delivery ETA", description = "Calculates estimated delivery time based on distance and traffic factors.")
    @GetMapping("/eta")
    public ResponseEntity<Integer> predictEta(
            @Parameter(description = "Restaurant latitude") @RequestParam Double restaurantLat,
            @Parameter(description = "Restaurant longitude") @RequestParam Double restaurantLng,
            @Parameter(description = "User latitude") @RequestParam Double userLat,
            @Parameter(description = "User longitude") @RequestParam Double userLng) {

        double distance = etaPredictionService.calculateDistance(restaurantLat, restaurantLng, userLat, userLng);
        Integer eta = etaPredictionService.predictEta(distance, restaurantLat, restaurantLng, userLat, userLng);

        return ResponseEntity.ok(eta);
    }

    @Operation(summary = "Get marketing offers", description = "Retrieves relevant promotional offers for the user.")
    @GetMapping("/offers/{userId}")
    public ResponseEntity<List<String>> getOffers(@PathVariable Long userId) {
        List<String> offers = List.of(
                "20% off on your next order",
                "Free delivery on orders above $30",
                "Buy 1 Get 1 on selected items");
        return ResponseEntity.ok(offers);
    }

    @Operation(summary = "Calculate distance", description = "Utility API to calculate the Haversine distance between two sets of coordinates.")
    @GetMapping("/distance")
    public ResponseEntity<Double> calculateDistance(
            @Parameter(description = "Origin latitude") @RequestParam Double lat1,
            @Parameter(description = "Origin longitude") @RequestParam Double lon1,
            @Parameter(description = "Destination latitude") @RequestParam Double lat2,
            @Parameter(description = "Destination longitude") @RequestParam Double lon2) {

        double distance = etaPredictionService.calculateDistance(lat1, lon1, lat2, lon2);
        return ResponseEntity.ok(distance);
    }
}
