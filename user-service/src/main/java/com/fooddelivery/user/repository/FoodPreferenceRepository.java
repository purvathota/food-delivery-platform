package com.fooddelivery.user.repository;

import com.fooddelivery.user.model.FoodPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FoodPreferenceRepository extends JpaRepository<FoodPreference, Long> {
    Optional<FoodPreference> findByUserId(Long userId);
}
