package com.fooddelivery.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.order.client.PaymentClient;
import com.fooddelivery.order.client.RestaurantClient;
import com.fooddelivery.order.client.UserClient;
import com.fooddelivery.order.dto.Cart;
import com.fooddelivery.order.dto.CartItem;
import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.dto.external.PaymentResponseDTO;
import com.fooddelivery.order.dto.external.RestaurantDTO;
import com.fooddelivery.order.dto.external.UserDTO;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.model.OrderStatus;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SuppressWarnings("null")
public class OrderIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @MockBean
    private CartService cartService;

    @MockBean
    private UserClient userClient;

    @MockBean
    private RestaurantClient restaurantClient;

    @MockBean
    private PaymentClient paymentClient;

    @MockBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void shouldPlaceOrderSuccessfully() throws Exception {
        Long userId = 1L;
        Long restaurantId = 1L;

        // Mock Cart
        CartItem cartItem = CartItem.builder()
                .menuItemId(1L)
                .menuItemName("Pizza")
                .quantity(2)
                .price(new BigDecimal("10.00"))
                .subtotal(new BigDecimal("20.00"))
                .build();

        Cart cart = Cart.builder()
                .cartId(String.valueOf(userId))
                .restaurantId(restaurantId)
                .items(List.of(cartItem))
                .totalAmount(new BigDecimal("20.00"))
                .build();

        when(cartService.getCart(String.valueOf(userId))).thenReturn(cart);
        when(userClient.getUserById(userId)).thenReturn(new UserDTO());
        when(restaurantClient.getRestaurantById(restaurantId)).thenReturn(new RestaurantDTO());

        PaymentResponseDTO paymentResponse = new PaymentResponseDTO();
        paymentResponse.setPaymentId(100L);
        paymentResponse.setStatus("SUCCESS");
        paymentResponse.setTransactionId("TXN123");

        when(paymentClient.processPayment(any())).thenReturn(paymentResponse);

        OrderRequest request = OrderRequest.builder()
                .deliveryAddress("123 Street")
                .specialInstructions("Extra cheese")
                .build();

        mockMvc.perform(post("/api/orders/" + userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.totalAmount").value(20.00))
                .andExpect(jsonPath("$.items", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void shouldGetOrderById() throws Exception {
        Order order = Order.builder()
                .userId(1L)
                .restaurantId(1L)
                .status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("15.00"))
                .deliveryAddress("Test Address")
                .build();
        Order savedOrder = orderRepository.save(order);

        mockMvc.perform(get("/api/orders/" + savedOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedOrder.getId()))
                .andExpect(jsonPath("$.totalAmount").value(15.00));
    }
}
