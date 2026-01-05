package com.fooddelivery.order.service;

import com.fooddelivery.order.client.PaymentClient;
import com.fooddelivery.order.client.RestaurantClient;
import com.fooddelivery.order.client.UserClient;
import com.fooddelivery.order.dto.Cart;
import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.dto.external.PaymentRequestDTO;
import com.fooddelivery.order.dto.external.PaymentResponseDTO;
import com.fooddelivery.order.exception.ApplicationException;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.model.OrderItem;
import com.fooddelivery.order.model.OrderStatus;
import com.fooddelivery.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserClient userClient;
    private final RestaurantClient restaurantClient;
    private final PaymentClient paymentClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final io.micrometer.core.instrument.MeterRegistry meterRegistry;

    @Transactional
    public Order placeOrder(Long userId, OrderRequest request) {
        io.micrometer.core.instrument.Timer.Sample sample = io.micrometer.core.instrument.Timer.start(meterRegistry);

        Cart cart = cartService.getCart(String.valueOf(userId));
        if (cart.getItems().isEmpty()) {
            throw new ApplicationException("Cart is empty", "EMPTY_CART");
        }

        // Validate user and restaurant exist
        userClient.getUserById(userId);
        restaurantClient.getRestaurantById(cart.getRestaurantId());

        Order order = Order.builder()
                .userId(userId)
                .restaurantId(cart.getRestaurantId())
                .status(OrderStatus.PENDING)
                .totalAmount(cart.getTotalAmount())
                .deliveryAddress(request.getDeliveryAddress())
                .specialInstructions(request.getSpecialInstructions())
                .build();

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(item -> OrderItem.builder()
                        .order(order)
                        .menuItemId(item.getMenuItemId())
                        .menuItemName(item.getMenuItemName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        // Process Payment
        try {
            PaymentRequestDTO paymentRequest = PaymentRequestDTO.builder()
                    .orderId(savedOrder.getId())
                    .userId(userId)
                    .amount(savedOrder.getTotalAmount())
                    .paymentMethod("CREDIT_CARD") // Hardcoded for demo
                    .build();

            PaymentResponseDTO paymentResponse = paymentClient.processPayment(paymentRequest);

            if ("SUCCESS".equalsIgnoreCase(paymentResponse.getStatus())) {
                savedOrder.setStatus(OrderStatus.CONFIRMED);
                savedOrder.setPaymentId(paymentResponse.getPaymentId());
                log.info("Payment successful for order: {}", savedOrder.getId());

                // Publish Order Confirmed Event
                String orderIdStr = savedOrder.getId() != null ? String.valueOf(savedOrder.getId()) : "0";
                kafkaTemplate.send("order-confirmed", java.util.Objects.requireNonNull(orderIdStr), savedOrder);
            } else {
                savedOrder.setStatus(OrderStatus.CANCELLED);
                log.warn("Payment failed for order: {}", savedOrder.getId());
            }
        } catch (Exception e) {
            log.error("Error processing payment", e);
            savedOrder.setStatus(OrderStatus.PENDING); // Retry logic could be here
        }

        Order finalOrder = orderRepository.save(savedOrder);
        cartService.clearCart(String.valueOf(userId));

        sample.stop(meterRegistry.timer("orders.processing.time"));
        meterRegistry.counter("orders.placed.total").increment();

        return finalOrder;
    }

    @SuppressWarnings("null")
    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(
                        () -> new com.fooddelivery.order.exception.ResourceNotFoundException("Order", "id", orderId));
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }
}
