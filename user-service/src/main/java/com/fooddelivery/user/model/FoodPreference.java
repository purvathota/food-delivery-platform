package com.fooddelivery.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "food_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User user;

    @ElementCollection
    @CollectionTable(name = "favorite_cuisines", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "cuisine")
    private Set<String> favoriteCuisines = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "dietary_restrictions", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "restriction")
    private Set<String> dietaryRestrictions = new HashSet<>();

    private boolean vegetarian = false;
    private boolean vegan = false;
    private boolean glutenFree = false;

    @ElementCollection
    @CollectionTable(name = "allergies", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "allergy")
    private Set<String> allergies = new HashSet<>();
}
