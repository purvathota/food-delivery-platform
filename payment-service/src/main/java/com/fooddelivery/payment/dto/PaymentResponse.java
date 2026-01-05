package com.fooddelivery.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response object containing payment transaction results")
public class PaymentResponse {
    @Schema(description = "Unique identifier for the payment record", example = "501")
    private Long paymentId;

    @Schema(description = "Current payment status", example = "COMPLETED")
    private String status;

    @Schema(description = "External or internal transaction reference number")
    private String transactionId;
}
