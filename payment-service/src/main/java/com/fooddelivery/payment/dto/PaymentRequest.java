package com.fooddelivery.payment.dto;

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
@Schema(description = "Request object for processing a payment")
public class PaymentRequest {
    @Schema(description = "Unique ID of the order being paid for", example = "1")
    private Long orderId;

    @Schema(description = "Unique ID of the user making the payment", example = "10")
    private Long userId;

    @Schema(description = "Payment amount", example = "45.99")
    private BigDecimal amount;

    @Schema(description = "Selected payment method type", example = "CREDIT_CARD")
    private String paymentMethod;
}
