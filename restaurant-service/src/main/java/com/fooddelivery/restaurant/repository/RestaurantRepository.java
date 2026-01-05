package com.fooddelivery.restaurant.repository;

import com.fooddelivery.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByIsActiveTrue();

    List<Restaurant> findByCuisineIgnoreCaseAndIsActiveTrue(String cuisine);

    List<Restaurant> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);

    List<Restaurant> findByCuisineIgnoreCaseAndNameContainingIgnoreCaseAndIsActiveTrue(String cuisine, String name);

    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND r.isOpen = true " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(r.latitude)) * " +
            "cos(radians(r.longitude) - radians(:longitude)) + " +
            "sin(radians(:latitude)) * sin(radians(r.latitude)))) < :radiusKm")
    List<Restaurant> findNearbyRestaurants(Double latitude, Double longitude, Double radiusKm);
}
