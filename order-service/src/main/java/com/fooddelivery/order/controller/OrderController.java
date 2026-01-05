package com.fooddelivery.order.controller;

import com.fooddelivery.order.dto.Cart;
import com.fooddelivery.order.dto.CartItem;
import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.service.CartService;
import com.fooddelivery.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order Management", description = "APIs for shopping cart management and order lifecycle")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    @Operation(summary = "Add item to cart", description = "Adds a menu item to the user's current shopping cart.")
    @PostMapping("/cart/{userId}")
    public ResponseEntity<Void> addItemToCart(
            @PathVariable Long userId,
            @Parameter(description = "ID of the restaurant") @RequestParam Long restaurantId,
            @RequestBody CartItem item) {
        cartService.addItemToCart(String.valueOf(userId), restaurantId, item);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get current cart", description = "Retrieves the contents and total price of the user's shopping cart.")
    @GetMapping("/cart/{userId}")
    public ResponseEntity<Cart> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCart(String.valueOf(userId)));
    }

    @Operation(summary = "Clear cart", description = "Removes all items from the user's shopping cart.")
    @DeleteMapping("/cart/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(String.valueOf(userId));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Place order", description = "Transitions the shopping cart into a new order to begin processing.")
    @ApiResponse(responseCode = "200", description = "Order placed successfully")
    @PostMapping("/{userId}")
    public ResponseEntity<Order> placeOrder(
            @PathVariable Long userId,
            @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.placeOrder(userId, request));
    }

    @Operation(summary = "Get order details")
    @ApiResponse(responseCode = "200", description = "Order found")
    @ApiResponse(responseCode = "404", description = "Order not found")
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @Operation(summary = "Get user order history")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getUserOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }
}
