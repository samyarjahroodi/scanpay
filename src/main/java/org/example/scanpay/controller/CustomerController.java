package org.example.scanpay.controller;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.entity.Payment;
import org.example.scanpay.entity.QrSession;
import org.example.scanpay.service.PaymentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class CustomerController {

    private final PaymentService paymentService;

    @GetMapping("/session/{qrToken}")
    public QrSession getQrSession(@PathVariable String qrToken) {
        return paymentService.getQrSession(qrToken);
    }

    @PostMapping("/{customerId}/approve/{qrToken}")
    public Payment approvePayment(@PathVariable Long customerId, @PathVariable String qrToken) {
        return paymentService.approvePayment(customerId, qrToken);
    }

}
