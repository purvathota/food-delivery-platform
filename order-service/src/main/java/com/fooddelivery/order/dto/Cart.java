package com.fooddelivery.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Shopping cart containing selected items for a user")
public class Cart {
    @Schema(description = "Unique identifier for the cart, typically same as userId", example = "1")
    private String cartId;

    @Schema(description = "Unique ID of the restaurant associated with the cart", example = "10")
    private Long restaurantId;

    @Builder.Default
    @Schema(description = "List of food items currently in the cart")
    private List<CartItem> items = new ArrayList<>();

    @Schema(description = "Grand total amount for all items in the cart")
    private BigDecimal totalAmount;

    public void calculateTotal() {
        this.totalAmount = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
