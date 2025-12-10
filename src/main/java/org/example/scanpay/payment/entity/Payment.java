package org.example.scanpay.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.scanpay.customer.entity.Customer;
import org.example.scanpay.merchant.entity.Merchant;
import org.example.scanpay.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(unique = true)
    private String qrToken;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime paidAt;
}
