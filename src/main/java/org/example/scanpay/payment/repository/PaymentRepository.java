package org.example.scanpay.payment.repository;

import org.example.scanpay.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByQrToken(String qrToken);

    List<Payment> getPaymentByQrToken(String qrToken);
}

