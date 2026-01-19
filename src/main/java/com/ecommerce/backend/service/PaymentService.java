package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.PaymentWebhookRequest;
import com.ecommerce.backend.model.Order;
import com.ecommerce.backend.model.OrderStatus;
import com.ecommerce.backend.model.Payment;
import com.ecommerce.backend.model.PaymentStatus;
import com.ecommerce.backend.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final RestTemplate restTemplate;

    @Value("${payment.mock.url:http://localhost:8081}")
    private String mockPaymentUrl;

    @Value("${payment.webhook.url:http://localhost:8080/api/webhooks/payment}")
    private String webhookUrl;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService, RestTemplate restTemplate) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public Payment createPayment(String orderId) {
        Order order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Cannot create payment for order with status: " + order.getStatus());
        }

        Optional<Payment> existingPayment = paymentRepository.findByOrderId(orderId);
        if (existingPayment.isPresent() && existingPayment.get().getStatus() == PaymentStatus.PENDING) {
            return existingPayment.get();
        }

        Payment payment = new Payment(orderId, order.getTotalAmount());
        payment = paymentRepository.save(payment);

        initiatePaymentWithMockService(payment);

        return payment;
    }

    private void initiatePaymentWithMockService(Payment payment) {
        try {
            Map<String, Object> paymentRequest = new HashMap<>();
            paymentRequest.put("paymentId", payment.getId());
            paymentRequest.put("orderId", payment.getOrderId());
            paymentRequest.put("amount", payment.getAmount());
            paymentRequest.put("webhookUrl", webhookUrl);

            String url = mockPaymentUrl + "/api/mock-payment/process";
            log.info("Initiating payment with mock service: {}", url);

            restTemplate.postForEntity(url, paymentRequest, String.class);

            log.info("Payment initiated successfully for payment ID: {}", payment.getId());
        } catch (Exception e) {
            log.error("Failed to initiate payment with mock service: {}", e.getMessage());
        }
    }

    @Transactional
    public void handlePaymentWebhook(PaymentWebhookRequest webhookRequest) {
        log.info("Received payment webhook: {}", webhookRequest);

        Payment payment = paymentRepository.findById(webhookRequest.getPaymentId())
                .orElseThrow(() -> new RuntimeException("Payment not found: " + webhookRequest.getPaymentId()));

        PaymentStatus newStatus = PaymentStatus.valueOf(webhookRequest.getStatus().toUpperCase());
        payment.setStatus(newStatus);
        payment.setExternalPaymentId(webhookRequest.getExternalPaymentId());
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        OrderStatus orderStatus = (newStatus == PaymentStatus.SUCCESS) ? OrderStatus.PAID : OrderStatus.FAILED;
        orderService.updateOrderStatus(payment.getOrderId(), orderStatus);

        log.info("Payment {} updated to status: {}, Order updated to: {}",
                payment.getId(), newStatus, orderStatus);
    }

    public Optional<Payment> getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<Payment> getPaymentById(String paymentId) {
        return paymentRepository.findById(paymentId);
    }
}
