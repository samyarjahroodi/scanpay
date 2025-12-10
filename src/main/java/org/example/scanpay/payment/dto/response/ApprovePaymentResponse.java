package org.example.scanpay.payment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ApprovePaymentResponse {
    private Long paymentId;
    private Long merchantId;
    private Long customerId;
    private BigDecimal amount;
    private String status;
}