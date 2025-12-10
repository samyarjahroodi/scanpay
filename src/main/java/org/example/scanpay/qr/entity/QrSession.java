package org.example.scanpay.qr.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class QrSession {
    private Long paymentId;
    private Long merchantId;
    private BigDecimal amount;
    private String sessionId;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

}
