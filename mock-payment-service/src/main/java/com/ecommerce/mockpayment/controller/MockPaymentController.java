package com.ecommerce.mockpayment.controller;

import com.ecommerce.mockpayment.model.PaymentRequest;
import com.ecommerce.mockpayment.model.WebhookPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/mock-payment")
public class MockPaymentController {

    private static final Logger log = LoggerFactory.getLogger(MockPaymentController.class);

    private final RestTemplate restTemplate;
    private final Random random = new Random();

    public MockPaymentController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processPayment(@RequestBody PaymentRequest request) {
        log.info("Received payment request: {}", request);

        String externalPaymentId = "PAY_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        processPaymentAsync(request, externalPaymentId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment is being processed");
        response.put("externalPaymentId", externalPaymentId);
        response.put("status", "PROCESSING");

        return ResponseEntity.ok(response);
    }

    @Async("taskExecutor")
    public void processPaymentAsync(PaymentRequest request, String externalPaymentId) {
        try {
            log.info("Processing payment asynchronously: {}", request.getPaymentId());

            Thread.sleep(3000);

            boolean isSuccess = random.nextDouble() < 0.8;
            String status = isSuccess ? "SUCCESS" : "FAILED";

            WebhookPayload payload = new WebhookPayload(
                    request.getPaymentId(),
                    externalPaymentId,
                    status,
                    request.getOrderId()
            );

            log.info("Sending webhook to {}: {}", request.getWebhookUrl(), payload);

            try {
                restTemplate.postForEntity(request.getWebhookUrl(), payload, String.class);
                log.info("Webhook sent successfully for payment: {}", request.getPaymentId());
            } catch (Exception e) {
                log.error("Failed to send webhook: {}", e.getMessage());
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", e.getMessage());
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Mock Payment Service");
        return ResponseEntity.ok(response);
    }
}
