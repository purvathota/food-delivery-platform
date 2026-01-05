package com.fooddelivery.delivery;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.delivery.dto.DeliveryRequest;
import com.fooddelivery.delivery.dto.UpdateLocationRequest;
import com.fooddelivery.delivery.model.DeliveryStatus;
import com.fooddelivery.delivery.model.Driver;
import com.fooddelivery.delivery.model.DriverStatus;
import com.fooddelivery.delivery.repository.DeliveryRepository;
import com.fooddelivery.delivery.repository.DriverRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SuppressWarnings("null")
public class DeliveryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @MockBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void setUp() {
        deliveryRepository.deleteAll();
        driverRepository.deleteAll();

        Driver driver = new Driver();
        driver.setName("John Doe");
        driver.setPhone("1234567890");
        driver.setVehicleNumber("CAR-123");
        driver.setEmail("john@example.com");
        driver.setStatus(DriverStatus.AVAILABLE);
        driverRepository.save(driver);
    }

    @Test
    void shouldCreateDeliveryAndAssignDriver() throws Exception {
        DeliveryRequest request = new DeliveryRequest();
        request.setOrderId(100L);
        request.setPickupAddress("Restaurant A");
        request.setDeliveryAddress("User Home B");

        mockMvc.perform(post("/api/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.driver.name").value("John Doe"));
    }

    @Test
    void shouldUpdateDeliveryStatus() throws Exception {
        // First create a delivery manually
        com.fooddelivery.delivery.model.Delivery delivery = new com.fooddelivery.delivery.model.Delivery();
        delivery.setOrderId(200L);
        delivery.setPickupAddress("Restaurant X");
        delivery.setDeliveryAddress("User Y");
        delivery.setStatus(DeliveryStatus.PENDING);
        delivery = deliveryRepository.save(delivery);

        mockMvc.perform(patch("/api/deliveries/" + delivery.getId() + "/status")
                .param("status", "PICKED_UP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PICKED_UP"))
                .andExpect(jsonPath("$.pickedUpAt").exists());
    }

    @Test
    void shouldUpdateDriverLocation() throws Exception {
        Driver driver = driverRepository.findAll().get(0);
        UpdateLocationRequest request = new UpdateLocationRequest();
        request.setLatitude("12.345");
        request.setLongitude("67.890");

        mockMvc.perform(patch("/api/deliveries/driver/" + driver.getId() + "/location")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/deliveries/drivers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].currentLatitude").value("12.345"));
    }
}
