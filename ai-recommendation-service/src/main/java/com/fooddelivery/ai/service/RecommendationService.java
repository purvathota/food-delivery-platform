package com.fooddelivery.ai.service;

import com.fooddelivery.ai.dto.RestaurantRecommendation;
import com.fooddelivery.ai.model.UserInteraction;
import com.fooddelivery.ai.repository.UserInteractionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AI-powered recommendation service using collaborative filtering
 * This is a simplified implementation using cosine similarity
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final UserInteractionRepository interactionRepository;

    /**
     * Get personalized restaurant recommendations for a user
     * Uses collaborative filtering based on user interaction history
     */
    @Cacheable(value = "recommendations", key = "#userId")
    public List<RestaurantRecommendation> getRecommendationsForUser(Long userId) {
        log.info("Generating recommendations for user: {}", userId);

        // Get user's interaction history
        List<UserInteraction> userInteractions = interactionRepository.findByUserId(userId);

        if (userInteractions.isEmpty()) {
            return getPopularRestaurants(); // Cold start problem
        }

        // Build user preference vector
        Map<Long, Double> userPreferences = buildUserPreferenceVector(userInteractions);

        // Find similar users and their preferences
        Map<Long, Double> recommendationScores = calculateRecommendationScores(userId, userPreferences);

        // Convert to recommendations
        return recommendationScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .map(entry -> RestaurantRecommendation.builder()
                        .restaurantId(entry.getKey())
                        .restaurantName("Restaurant #" + entry.getKey()) // In real app, fetch from Restaurant Service
                        .score(entry.getValue())
                        .reason(generateReason(entry.getKey(), userPreferences))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Build user preference vector from interaction history
     */
    private Map<Long, Double> buildUserPreferenceVector(List<UserInteraction> interactions) {
        Map<Long, Double> preferences = new HashMap<>();

        for (UserInteraction interaction : interactions) {
            Long restaurantId = interaction.getRestaurantId();
            double weight = getInteractionWeight(interaction);

            preferences.merge(restaurantId, weight, (a, b) -> a + b);
        }

        return preferences;
    }

    /**
     * Calculate weight for different interaction types
     */
    private double getInteractionWeight(UserInteraction interaction) {
        return switch (interaction.getInteractionType()) {
            case "ORDER" -> 5.0;
            case "FAVORITE" -> 3.0;
            case "RATING" -> interaction.getRating() != null ? interaction.getRating() : 2.0;
            case "VIEW" -> 1.0;
            default -> 0.5;
        };
    }

    /**
     * Calculate recommendation scores using collaborative filtering
     */
    private Map<Long, Double> calculateRecommendationScores(Long userId, Map<Long, Double> userPreferences) {
        Map<Long, Double> scores = new HashMap<>();

        // Find similar users
        List<UserInteraction> allInteractions = interactionRepository.findTop1000ByOrderByTimestampDesc();
        Map<Long, Map<Long, Double>> otherUserPreferences = new HashMap<>();

        for (UserInteraction interaction : allInteractions) {
            if (!interaction.getUserId().equals(userId)) {
                otherUserPreferences
                        .computeIfAbsent(interaction.getUserId(), k -> new HashMap<>())
                        .merge(interaction.getRestaurantId(), getInteractionWeight(interaction), (a, b) -> a + b);
            }
        }

        // Calculate similarity and generate recommendations
        for (Map.Entry<Long, Map<Long, Double>> otherUser : otherUserPreferences.entrySet()) {
            double similarity = calculateCosineSimilarity(userPreferences, otherUser.getValue());

            if (similarity > 0.3) { // Similarity threshold
                for (Map.Entry<Long, Double> pref : otherUser.getValue().entrySet()) {
                    if (!userPreferences.containsKey(pref.getKey())) {
                        scores.merge(pref.getKey(), similarity * pref.getValue(), (a, b) -> a + b);
                    }
                }
            }
        }

        return scores;
    }

    /**
     * Calculate cosine similarity between two preference vectors
     */
    private double calculateCosineSimilarity(Map<Long, Double> vec1, Map<Long, Double> vec2) {
        double dotProduct = 0.0;
        double magnitude1 = 0.0;
        double magnitude2 = 0.0;

        Set<Long> allKeys = new HashSet<>(vec1.keySet());
        allKeys.addAll(vec2.keySet());

        for (Long key : allKeys) {
            double val1 = vec1.getOrDefault(key, 0.0);
            double val2 = vec2.getOrDefault(key, 0.0);

            dotProduct += val1 * val2;
            magnitude1 += val1 * val1;
            magnitude2 += val2 * val2;
        }

        if (magnitude1 == 0.0 || magnitude2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(magnitude1) * Math.sqrt(magnitude2));
    }

    /**
     * Get popular restaurants for cold start
     */
    private List<RestaurantRecommendation> getPopularRestaurants() {
        log.info("Using popular restaurants for cold start");

        Map<Long, Long> restaurantCounts = interactionRepository.findTop1000ByOrderByTimestampDesc()
                .stream()
                .collect(Collectors.groupingBy(UserInteraction::getRestaurantId, Collectors.counting()));

        return restaurantCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> RestaurantRecommendation.builder()
                        .restaurantId(entry.getKey())
                        .restaurantName("Restaurant #" + entry.getKey())
                        .score(entry.getValue().doubleValue())
                        .reason("Popular choice")
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Generate explanation for why restaurant was recommended
     */
    private String generateReason(Long restaurantId, Map<Long, Double> userPreferences) {
        // In a real implementation, analyze user preferences to generate meaningful
        // reasons
        return "Based on your order history and similar users' preferences";
    }
}
