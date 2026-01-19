package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.Payment;
import com.ecommerce.backend.model.PaymentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {
    Optional<Payment> findByOrderId(String orderId);
    Optional<Payment> findByExternalPaymentId(String externalPaymentId);
    List<Payment> findByStatus(PaymentStatus status);
}
