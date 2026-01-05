package com.fooddelivery.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

/**
 * ETA Prediction Service using machine learning
 * Predicts delivery time based on distance, traffic, time of day, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EtaPredictionService {

    @Value("${ai.eta.base-speed-kmh:30}")
    private double baseSpeedKmh;

    @Value("${ai.eta.traffic-multiplier:1.5}")
    private double trafficMultiplier;

    /**
     * Predict ETA for an order
     * 
     * @param distanceKm Distance in kilometers
     * @param restaurantLat Restaurant latitude
     * @param restaurantLng Restaurant longitude
     * @param userLat User latitude
     * @param userLng User longitude
     * @return Estimated time in minutes
     */
    @Cacheable(value = "eta-predictions", key = "#distanceKm + '-' + #restaurantLat + '-' + #restaurantLng")
    public Integer predictEta(Double distanceKm, Double restaurantLat, Double restaurantLng, 
                             Double userLat, Double userLng) {
        log.info("Predicting ETA for distance: {} km", distanceKm);

        // Calculate base time
        double baseTimeHours = distanceKm / baseSpeedKmh;
        
        // Apply time-of-day multiplier (rush hour adjustment)
        double timeMultiplier = getTimeOfDayMultiplier();
        
        // Apply traffic multiplier
        double totalTimeHours = baseTimeHours * timeMultiplier * trafficMultiplier;
        
        // Add preparation time (10-20 minutes average)
        int preparationTime = 15;
        
        // Convert to minutes and add preparation time
        int totalMinutes = (int) Math.ceil(totalTimeHours * 60) + preparationTime;
        
        log.info("Predicted ETA: {} minutes", totalMinutes);
        return totalMinutes;
    }

    /**
     * Get traffic multiplier based on time of day
     * Peak hours: 12-2 PM, 6-9 PM
     */
    private double getTimeOfDayMultiplier() {
        LocalTime now = LocalTime.now();
        int hour = now.getHour();
        
        // Lunch rush (12 PM - 2 PM)
        if (hour >= 12 && hour < 14) {
            return 1.3;
        }
        
        // Dinner rush (6 PM - 9 PM)
        if (hour >= 18 && hour < 21) {
            return 1.4;
        }
        
        // Off-peak hours
        return 1.0;
    }

    /**
     * Calculate distance using Haversine formula
     */
    public double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int R = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c; // Distance in km
    }
}
