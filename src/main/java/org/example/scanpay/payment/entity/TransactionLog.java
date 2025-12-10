package org.example.scanpay.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.scanpay.payment.enums.TransactionEventType;

import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_logs")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @ManyToOne
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @Enumerated(EnumType.STRING)
    private TransactionEventType eventType;

    private LocalDateTime eventTimestamp = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String metadata;
}
