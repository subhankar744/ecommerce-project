package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.ApiResponse;
import com.ecommerce.backend.dto.PaymentRequest;
import com.ecommerce.backend.dto.PaymentWebhookRequest;
import com.ecommerce.backend.model.Payment;
import com.ecommerce.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/payments/create")
    public ResponseEntity<ApiResponse<Payment>> createPayment(@Valid @RequestBody PaymentRequest request) {
        try {
            Payment payment = paymentService.createPayment(request.getOrderId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Payment initiated successfully", payment));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/api/webhooks/payment")
    public ResponseEntity<ApiResponse<String>> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        try {
            log.info("Received payment webhook: {}", request);
            paymentService.handlePaymentWebhook(request);
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully", "OK"));
        } catch (RuntimeException e) {
            log.error("Error processing webhook: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/api/payments/order/{orderId}")
    public ResponseEntity<ApiResponse<Payment>> getPaymentByOrderId(@PathVariable String orderId) {
        return paymentService.getPaymentByOrderId(orderId)
                .map(payment -> ResponseEntity.ok(ApiResponse.success(payment)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Payment not found for order")));
    }

    @GetMapping("/api/payments/{paymentId}")
    public ResponseEntity<ApiResponse<Payment>> getPaymentById(@PathVariable String paymentId) {
        return paymentService.getPaymentById(paymentId)
                .map(payment -> ResponseEntity.ok(ApiResponse.success(payment)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Payment not found")));
    }
}
