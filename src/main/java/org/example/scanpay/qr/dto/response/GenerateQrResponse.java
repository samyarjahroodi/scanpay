package org.example.scanpay.qr.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenerateQrResponse {
    private String qrToken;
    private String message;
}
