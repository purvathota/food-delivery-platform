package com.fooddelivery.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodPreferenceRequest {
    private Set<String> favoriteCuisines;
    private Set<String> dietaryRestrictions;
    private boolean vegetarian;
    private boolean vegan;
    private boolean glutenFree;
    private Set<String> allergies;
}
