package com.fooddelivery.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.user.dto.AuthResponse;
import com.fooddelivery.user.dto.FoodPreferenceRequest;
import com.fooddelivery.user.dto.RegisterRequest;
import com.fooddelivery.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SuppressWarnings("null")
public class UserProfileIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private String token;
    private Long userId;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();

        // Register a user to get token and ID
        RegisterRequest request = new RegisterRequest();
        request.setEmail("profile@example.com");
        request.setPassword("password123");
        request.setFirstName("Profile");
        request.setLastName("User");

        MvcResult result = mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(result.getResponse().getContentAsString(),
                AuthResponse.class);
        this.token = "Bearer " + authResponse.getToken();
        this.userId = authResponse.getUserId();
    }

    @Test
    void shouldGetUserDetails() throws Exception {
        mockMvc.perform(get("/api/users/" + userId)
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("profile@example.com"))
                .andExpect(jsonPath("$.firstName").value("Profile"));
    }

    @Test
    void shouldUpdateFoodPreferences() throws Exception {
        FoodPreferenceRequest request = new FoodPreferenceRequest();
        request.setFavoriteCuisines(java.util.Set.of("Italian", "Indian"));
        request.setVegetarian(true);
        request.setAllergies(java.util.Set.of("Peanuts"));

        mockMvc.perform(put("/api/users/" + userId + "/preferences")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vegetarian").value(true))
                .andExpect(jsonPath("$.favoriteCuisines[0]").value("Italian"));
    }

    @Test
    void shouldGetFoodPreferences() throws Exception {
        mockMvc.perform(get("/api/users/" + userId + "/preferences")
                .header("Authorization", token))
                .andExpect(status().isOk());
    }
}
