package com.fooddelivery.restaurant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.restaurant.model.MenuItem;
import com.fooddelivery.restaurant.model.Restaurant;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SuppressWarnings("null")
public class RestaurantIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @MockBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void setUp() {
        menuItemRepository.deleteAll();
        restaurantRepository.deleteAll();

        Restaurant r1 = new Restaurant();
        r1.setName("Pizza Place");
        r1.setCuisine("Italian");
        r1.setAddress("123 Pizza St");
        r1.setActive(true);
        r1.setOpen(true);
        r1.setLatitude(40.7128);
        r1.setLongitude(-74.0060);
        restaurantRepository.save(r1);

        Restaurant r2 = new Restaurant();
        r2.setName("Burger Joint");
        r2.setCuisine("American");
        r2.setAddress("456 Burger Ave");
        r2.setActive(true);
        r2.setOpen(true);
        r2.setLatitude(40.7306);
        r2.setLongitude(-73.9352);
        restaurantRepository.save(r2);
    }

    @Test
    void shouldGetAllRestaurants() throws Exception {
        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldSearchRestaurantsByName() throws Exception {
        mockMvc.perform(get("/api/restaurants").param("name", "pizza"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Pizza Place"));
    }

    @Test
    void shouldSearchRestaurantsByCuisine() throws Exception {
        mockMvc.perform(get("/api/restaurants").param("cuisine", "American"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Burger Joint"));
    }

    @Test
    void shouldGetNearbyRestaurants() throws Exception {
        // Point near Pizza Place
        mockMvc.perform(get("/api/restaurants/nearby")
                .param("latitude", "40.7120")
                .param("longitude", "-74.0050")
                .param("radiusKm", "5.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Pizza Place"));
    }

    @Test
    void shouldAddMenuItem() throws Exception {
        Restaurant restaurant = restaurantRepository.findAll().get(0);

        MenuItem item = new MenuItem();
        item.setName("Margherita Pizza");
        item.setPrice(12.99);
        item.setCategory("Main");
        item.setAvailable(true);

        mockMvc.perform(post("/api/restaurants/" + restaurant.getId() + "/menu")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Margherita Pizza"));
    }
}
