package com.fooddelivery.payment.service;

import com.fooddelivery.payment.dto.PaymentRequest;
import com.fooddelivery.payment.dto.PaymentResponse;
import com.fooddelivery.payment.model.Payment;
import com.fooddelivery.payment.model.PaymentStatus;
import com.fooddelivery.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

        private final PaymentRepository paymentRepository;
        private final io.micrometer.core.instrument.MeterRegistry meterRegistry;

        @Transactional
        @SuppressWarnings("null")
        public PaymentResponse processPayment(PaymentRequest request) {
                log.info("Processing payment for order: {}", request.getOrderId());

                // Track start of processing
                var sample = io.micrometer.core.instrument.Timer.start(meterRegistry);

                // Simple mock logic: Success if amount > 0
                PaymentStatus status = (request.getAmount().doubleValue() > 0)
                                ? PaymentStatus.COMPLETED
                                : PaymentStatus.FAILED;

                Payment payment = Payment.builder()
                                .orderId(request.getOrderId())
                                .userId(request.getUserId())
                                .amount(request.getAmount())
                                .paymentMethod(request.getPaymentMethod())
                                .status(status)
                                .transactionId(UUID.randomUUID().toString())
                                .build();

                Payment savedPayment = paymentRepository.save(payment);

                sample.stop(meterRegistry.timer("payment.processing.time"));
                meterRegistry.counter("payment.status.total", "status", savedPayment.getStatus().name()).increment();

                return PaymentResponse.builder()
                                .paymentId(savedPayment.getId())
                                .status(savedPayment.getStatus().name())
                                .transactionId(savedPayment.getTransactionId())
                                .build();
        }

        public Payment getPaymentByOrderId(Long orderId) {
                return paymentRepository.findByOrderId(orderId)
                                .orElseThrow(() -> new com.fooddelivery.payment.exception.ResourceNotFoundException(
                                                "Payment",
                                                "orderId", orderId));
        }

        public List<Payment> getPaymentsByUserId(Long userId) {
                return paymentRepository.findByUserId(userId);
        }
}
