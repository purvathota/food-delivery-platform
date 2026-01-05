package com.fooddelivery.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "user_interactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInteraction {
    
    @Id
    private String id;
    
    private Long userId;
    private Long restaurantId;
    private Long menuItemId;
    private String interactionType; // VIEW, ORDER, FAVORITE, RATING
    private Double rating;
    private Map<String, Object> metadata;
    private LocalDateTime timestamp;
}
