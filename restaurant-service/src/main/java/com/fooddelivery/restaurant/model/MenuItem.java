package com.fooddelivery.restaurant.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "menu_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "MenuItem entity representing a food item in a restaurant's menu")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique ID of the menu item", example = "1")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    @JsonIgnore
    @Schema(hidden = true)
    private Restaurant restaurant;

    @Column(nullable = false)
    @Schema(description = "Name of the dish", example = "Margherita Pizza")
    private String name;

    @Schema(description = "Detailed description of the dish")
    private String description;

    @Column(nullable = false)
    @Schema(description = "Price of the dish", example = "12.99")
    private Double price;

    @Schema(description = "Dish category", example = "Main Course")
    private String category;

    @Schema(description = "URL to dish image")
    private String imageUrl;

    @Schema(description = "Whether the dish is vegetarian")
    private boolean vegetarian = false;

    @Schema(description = "Whether the dish is vegan")
    private boolean vegan = false;

    @Schema(description = "Whether the dish is gluten-free")
    private boolean glutenFree = false;

    @Schema(description = "Whether the dish is currently available")
    private boolean available = true;

    @Schema(description = "Estimated preparation time in minutes", example = "15")
    private Integer preparationTime;
}
