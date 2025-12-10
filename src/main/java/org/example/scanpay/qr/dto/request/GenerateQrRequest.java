package org.example.scanpay.qr.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GenerateQrRequest {
    private BigDecimal amount;
}
