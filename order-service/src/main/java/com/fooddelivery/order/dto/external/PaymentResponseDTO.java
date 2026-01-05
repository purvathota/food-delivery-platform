package com.fooddelivery.order.dto.external;

import lombok.Data;

@Data
public class PaymentResponseDTO {
    private Long paymentId;
    private String status;
    private String transactionId;
}
