package com.fooddelivery.order.client;

import com.fooddelivery.order.dto.external.PaymentResponseDTO;
import com.fooddelivery.order.dto.external.PaymentRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PAYMENT-SERVICE", path = "/api/payments")
public interface PaymentClient {

    @PostMapping("/process")
    PaymentResponseDTO processPayment(@RequestBody PaymentRequestDTO request);
}
