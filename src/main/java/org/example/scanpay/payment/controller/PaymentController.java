package org.example.scanpay.payment.controller;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.payment.service.impl.PaymentServiceImpl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentServiceImpl paymentService;

    @GetMapping("/{qrToken}")
    public Payment getPayment(@PathVariable String qrToken) {
        return paymentService.getPaymentByToken(qrToken);
    }
}
