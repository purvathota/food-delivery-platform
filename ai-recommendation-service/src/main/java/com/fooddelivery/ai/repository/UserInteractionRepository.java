package com.fooddelivery.ai.repository;

import com.fooddelivery.ai.model.UserInteraction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserInteractionRepository extends MongoRepository<UserInteraction, String> {
    List<UserInteraction> findByUserId(Long userId);
    List<UserInteraction> findTop1000ByOrderByTimestampDesc();
    List<UserInteraction> findByRestaurantId(Long restaurantId);
}
