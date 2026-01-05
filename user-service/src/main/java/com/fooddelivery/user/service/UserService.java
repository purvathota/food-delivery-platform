package com.fooddelivery.user.service;

import com.fooddelivery.user.dto.*;
import com.fooddelivery.user.exception.DuplicateResourceException;
import com.fooddelivery.user.exception.ResourceNotFoundException;
import com.fooddelivery.user.model.FoodPreference;
import com.fooddelivery.user.model.User;
import com.fooddelivery.user.repository.FoodPreferenceRepository;
import com.fooddelivery.user.repository.UserRepository;
import com.fooddelivery.user.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

        private final UserRepository userRepository;
        private final FoodPreferenceRepository foodPreferenceRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtTokenProvider jwtTokenProvider;
        private final AuthenticationManager authenticationManager;

        @Transactional
        public AuthResponse register(RegisterRequest request) {
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new DuplicateResourceException("User", "email", request.getEmail());
                }

                User user = new User();
                user.setEmail(request.getEmail());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                user.setFirstName(request.getFirstName());
                user.setLastName(request.getLastName());
                user.setPhone(request.getPhone());

                Set<String> roles = new HashSet<>();
                roles.add("ROLE_USER");
                user.setRoles(roles);
                user.setActive(true);

                User savedUser = userRepository.save(user);

                // Create default food preference
                FoodPreference foodPreference = new FoodPreference();
                foodPreference.setUser(savedUser);
                foodPreferenceRepository.save(foodPreference);

                UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                                .username(savedUser.getEmail())
                                .password(savedUser.getPassword())
                                .roles("USER")
                                .build();

                String token = jwtTokenProvider.generateToken(userDetails);

                return AuthResponse.builder()
                                .token(token)
                                .email(savedUser.getEmail())
                                .firstName(savedUser.getFirstName())
                                .lastName(savedUser.getLastName())
                                .userId(savedUser.getId())
                                .roles(savedUser.getRoles())
                                .build();
        }

        public AuthResponse login(LoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

                User user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

                UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                                .username(user.getEmail())
                                .password(user.getPassword())
                                .roles(user.getRoles().stream().map(r -> r.replace("ROLE_", "")).toArray(String[]::new))
                                .build();

                String token = jwtTokenProvider.generateToken(userDetails);

                return AuthResponse.builder()
                                .token(token)
                                .email(user.getEmail())
                                .firstName(user.getFirstName())
                                .lastName(user.getLastName())
                                .userId(user.getId())
                                .roles(user.getRoles())
                                .build();
        }

        public User getUserById(@lombok.NonNull Long id) {
                return userRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        }

        @Transactional
        public FoodPreference updateFoodPreferences(@lombok.NonNull Long userId, FoodPreferenceRequest request) {
                User user = getUserById(userId);

                FoodPreference foodPreference = foodPreferenceRepository.findByUserId(userId)
                                .orElseGet(() -> {
                                        FoodPreference newPref = new FoodPreference();
                                        newPref.setUser(user);
                                        return newPref;
                                });

                foodPreference.setFavoriteCuisines(request.getFavoriteCuisines());
                foodPreference.setDietaryRestrictions(request.getDietaryRestrictions());
                foodPreference.setVegetarian(request.isVegetarian());
                foodPreference.setVegan(request.isVegan());
                foodPreference.setGlutenFree(request.isGlutenFree());
                foodPreference.setAllergies(request.getAllergies());

                return foodPreferenceRepository.save(foodPreference);
        }

        public FoodPreference getFoodPreferences(@lombok.NonNull Long userId) {
                return foodPreferenceRepository.findByUserId(userId)
                                .orElseThrow(() -> new ResourceNotFoundException("Food preferences", "userId", userId));
        }
}
