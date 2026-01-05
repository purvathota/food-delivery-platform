package com.fooddelivery.user.controller;

import com.fooddelivery.user.dto.*;
import com.fooddelivery.user.model.FoodPreference;
import com.fooddelivery.user.model.User;
import com.fooddelivery.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for user registration, authentication, and profile management")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Register a new user", description = "Creates a new user account and returns an authentication token.")
    @ApiResponse(responseCode = "200", description = "User registered successfully", content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid input or user already exists")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @Operation(summary = "User login", description = "Authenticates a user and returns a JWT token.")
    @ApiResponse(responseCode = "200", description = "Login successful", content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @Operation(summary = "Get user by ID", description = "Retrieves user details by their unique ID. Requires authentication.")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Update food preferences", description = "Updates user's dietary preferences and allergies.")
    @PutMapping("/{id}/preferences")
    public ResponseEntity<FoodPreference> updateFoodPreferences(
            @PathVariable Long id,
            @RequestBody FoodPreferenceRequest request) {
        return ResponseEntity.ok(userService.updateFoodPreferences(id, request));
    }

    @Operation(summary = "Get food preferences", description = "Retrieves user's dietary preferences and allergies.")
    @GetMapping("/{id}/preferences")
    public ResponseEntity<FoodPreference> getFoodPreferences(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getFoodPreferences(id));
    }
}
