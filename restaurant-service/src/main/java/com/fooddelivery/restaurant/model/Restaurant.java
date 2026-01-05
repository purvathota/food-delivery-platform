package com.fooddelivery.restaurant.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Restaurant entity representing a food establishment")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique ID of the restaurant", example = "1")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "Name of the restaurant", example = "Pizza Palace")
    private String name;

    @Schema(description = "Brief description of the restaurant")
    private String description;

    @Schema(description = "Type of cuisine", example = "Italian")
    private String cuisine;

    @Column(nullable = false)
    @Schema(description = "Restaurant street address")
    private String address;

    @Column(nullable = false)
    @Schema(description = "Latitude for geolocation")
    private Double latitude;

    @Column(nullable = false)
    @Schema(description = "Longitude for geolocation")
    private Double longitude;

    @Schema(description = "Contact phone number")
    private String phone;

    @Schema(description = "URL to restaurant cover image")
    private String imageUrl;

    @Schema(description = "Average star rating", example = "4.5")
    private Double rating = 0.0;

    @Schema(description = "Total number of reviews")
    private Integer totalReviews = 0;

    @Schema(description = "Estimated delivery time in minutes", example = "30")
    private Integer deliveryTime;

    @Schema(description = "Delivery fee amount", example = "2.99")
    private Double deliveryFee;

    @Schema(description = "Minimum order amount", example = "15.0")
    private Double minimumOrder;

    @Schema(description = "Whether the restaurant is currently accepting orders")
    private boolean isOpen = true;

    @Schema(description = "Whether the restaurant record is active")
    private boolean isActive = true;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<MenuItem> menuItems = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
