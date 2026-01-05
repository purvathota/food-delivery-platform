package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant.model.MenuItem;
import com.fooddelivery.restaurant.model.Restaurant;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findByIsActiveTrue();
    }

    public Restaurant getRestaurantById(@lombok.NonNull Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));
    }

    public List<Restaurant> searchRestaurants(String name, String cuisine) {
        if (name != null && cuisine != null) {
            return restaurantRepository.findByCuisineIgnoreCaseAndNameContainingIgnoreCaseAndIsActiveTrue(cuisine,
                    name);
        } else if (name != null) {
            return restaurantRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name);
        } else if (cuisine != null) {
            return restaurantRepository.findByCuisineIgnoreCaseAndIsActiveTrue(cuisine);
        }
        return getAllRestaurants();
    }

    public List<Restaurant> getNearbyRestaurants(Double latitude, Double longitude, Double radiusKm) {
        return restaurantRepository.findNearbyRestaurants(latitude, longitude, radiusKm);
    }

    @Transactional
    public Restaurant createRestaurant(@lombok.NonNull Restaurant restaurant) {
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        // Publish event to Kafka
        kafkaTemplate.send("restaurant-created", String.valueOf(savedRestaurant.getId()), savedRestaurant);
        log.info("Restaurant created and event published: {}", savedRestaurant.getId());
        return savedRestaurant;
    }

    @Transactional
    public Restaurant updateRestaurant(@lombok.NonNull Long id, @lombok.NonNull Restaurant restaurant) {
        Restaurant existing = getRestaurantById(id);
        existing.setName(restaurant.getName());
        existing.setDescription(restaurant.getDescription());
        existing.setCuisine(restaurant.getCuisine());
        existing.setAddress(restaurant.getAddress());
        existing.setLatitude(restaurant.getLatitude());
        existing.setLongitude(restaurant.getLongitude());
        existing.setPhone(restaurant.getPhone());
        existing.setImageUrl(restaurant.getImageUrl());
        existing.setDeliveryTime(restaurant.getDeliveryTime());
        existing.setDeliveryFee(restaurant.getDeliveryFee());
        existing.setMinimumOrder(restaurant.getMinimumOrder());
        existing.setOpen(restaurant.isOpen());

        Restaurant updated = restaurantRepository.save(existing);
        kafkaTemplate.send("restaurant-updated", String.valueOf(updated.getId()), updated);
        return updated;
    }

    public List<MenuItem> getMenuItems(@lombok.NonNull Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    @Transactional
    public MenuItem addMenuItem(@lombok.NonNull Long restaurantId, @lombok.NonNull MenuItem menuItem) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        menuItem.setRestaurant(restaurant);
        MenuItem saved = menuItemRepository.save(menuItem);

        // Publish menu update event
        kafkaTemplate.send("menu-updated", String.valueOf(restaurantId), saved);
        log.info("Menu item added for restaurant {}: {}", restaurantId, saved.getId());
        return saved;
    }

    @Transactional
    public MenuItem updateMenuItem(@lombok.NonNull Long id, @lombok.NonNull MenuItem menuItem) {
        MenuItem existing = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", id));

        existing.setName(menuItem.getName());
        existing.setDescription(menuItem.getDescription());
        existing.setPrice(menuItem.getPrice());
        existing.setCategory(menuItem.getCategory());
        existing.setImageUrl(menuItem.getImageUrl());
        existing.setVegetarian(menuItem.isVegetarian());
        existing.setVegan(menuItem.isVegan());
        existing.setGlutenFree(menuItem.isGlutenFree());
        existing.setAvailable(menuItem.isAvailable());
        existing.setPreparationTime(menuItem.getPreparationTime());

        MenuItem updated = menuItemRepository.save(existing);
        kafkaTemplate.send("menu-updated", String.valueOf(existing.getRestaurant().getId()), updated);
        return updated;
    }
}
