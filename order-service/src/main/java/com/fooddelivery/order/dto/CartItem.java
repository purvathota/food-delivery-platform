package com.fooddelivery.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Item details within a shopping cart")
public class CartItem {
    @Schema(description = "Unique ID of the menu item", example = "101")
    private Long menuItemId;

    @Schema(description = "Name of the dish", example = "Margherita Pizza")
    private String menuItemName;

    @Schema(description = "Ordered quantity", example = "2")
    private Integer quantity;

    @Schema(description = "Unit price of the item")
    private BigDecimal price;

    @Schema(description = "Subtotal for this item (price * quantity)")
    private BigDecimal subtotal;
}
