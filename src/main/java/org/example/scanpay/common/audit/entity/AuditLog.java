package org.example.scanpay.common.audit.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;        // PAYMENT_APPROVED, QR_GENERATED
    private String actorType;     // CUSTOMER, MERCHANT, SYSTEM
    private Long actorId;

    private String resourceType;  // PAYMENT, QR, AUTH
    private String resourceId;

    private String status;        // SUCCESS, FAILED

    @Column(length = 1000)
    private String details;

    private LocalDateTime createdAt;
}
