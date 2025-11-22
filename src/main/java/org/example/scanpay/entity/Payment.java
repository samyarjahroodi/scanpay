package org.example.scanpay.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.scanpay.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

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
