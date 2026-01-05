package com.fooddelivery.order.dto.external;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RestaurantDTO {
    private Long id;
    private String name;
    private boolean open;
    private BigDecimal deliveryFee;
    private BigDecimal minimumOrder;
}
