package org.example.scanpay.payment.dto.request;

import lombok.Data;

@Data
public class ApprovePaymentRequest {
    private Long customerId;
    private String qrToken;
}
