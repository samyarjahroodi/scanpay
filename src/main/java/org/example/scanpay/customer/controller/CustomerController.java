package org.example.scanpay.customer.controller;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.common.response.ApiResponse;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.payment.service.impl.PaymentServiceImpl;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class CustomerController {

    private final PaymentServiceImpl paymentService;

    @PostMapping("/{customerId}/approve/{qrToken}")
    public ApiResponse<Payment> approvePayment(@PathVariable Long customerId, @PathVariable String qrToken) {
        return ApiResponse.success(paymentService.approvePayment(customerId, qrToken));
    }

}
