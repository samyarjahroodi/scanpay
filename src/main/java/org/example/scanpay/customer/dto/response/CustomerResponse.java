package org.example.scanpay.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CustomerResponse {
    private Long customerId;
    private String name;
    private String phoneNumber;
    private BigDecimal walletBalance;
}
