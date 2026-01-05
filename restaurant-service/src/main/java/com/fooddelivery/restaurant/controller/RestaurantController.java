package com.fooddelivery.restaurant.controller;

import com.fooddelivery.restaurant.model.MenuItem;
import com.fooddelivery.restaurant.model.Restaurant;
import com.fooddelivery.restaurant.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurant Management", description = "APIs for restaurant discovery, menu management, and searches")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @Operation(summary = "Get all restaurants", description = "Retrieves a list of all restaurants or searches by name and cuisine.")
    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants(
            @Parameter(description = "Search by restaurant name") @RequestParam(required = false) String name,
            @Parameter(description = "Search by cuisine type") @RequestParam(required = false) String cuisine) {
        if (name != null || cuisine != null) {
            return ResponseEntity.ok(restaurantService.searchRestaurants(name, cuisine));
        }
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    @Operation(summary = "Get restaurant by ID", description = "Retrieves detailed information about a specific restaurant.")
    @ApiResponse(responseCode = "200", description = "Restaurant found")
    @ApiResponse(responseCode = "404", description = "Restaurant not found")
    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @Operation(summary = "Get nearby restaurants", description = "Searches for restaurants within a specific radius of coordinates.")
    @GetMapping("/nearby")
    public ResponseEntity<List<Restaurant>> getNearbyRestaurants(
            @Parameter(description = "Latitude of the center point") @RequestParam Double latitude,
            @Parameter(description = "Longitude of the center point") @RequestParam Double longitude,
            @Parameter(description = "Search radius in kilometers") @RequestParam(defaultValue = "10.0") Double radiusKm) {
        return ResponseEntity.ok(restaurantService.getNearbyRestaurants(latitude, longitude, radiusKm));
    }

    @Operation(summary = "Create a new restaurant", description = "Adds a new restaurant establishment to the platform. Requires Admin role.")
    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody Restaurant restaurant) {
        return ResponseEntity.ok(restaurantService.createRestaurant(restaurant));
    }

    @Operation(summary = "Update restaurant details")
    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(@PathVariable Long id, @RequestBody Restaurant restaurant) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, restaurant));
    }

    @Operation(summary = "Get menu items", description = "Retrieves the full menu for a specific restaurant.")
    @GetMapping("/{id}/menu")
    public ResponseEntity<List<MenuItem>> getMenuItems(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getMenuItems(id));
    }

    @Operation(summary = "Add menu item", description = "Adds a new item to a restaurant's menu.")
    @PostMapping("/{id}/menu")
    public ResponseEntity<MenuItem> addMenuItem(@PathVariable Long id, @RequestBody MenuItem menuItem) {
        return ResponseEntity.ok(restaurantService.addMenuItem(id, menuItem));
    }

    @Operation(summary = "Update menu item")
    @PutMapping("/menu/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable Long id, @RequestBody MenuItem menuItem) {
        return ResponseEntity.ok(restaurantService.updateMenuItem(id, menuItem));
    }
}
