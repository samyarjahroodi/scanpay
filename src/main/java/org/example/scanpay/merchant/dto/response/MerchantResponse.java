package org.example.scanpay.merchant.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class MerchantResponse {
    private Long merchantId;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDateTime createdAt;
}
