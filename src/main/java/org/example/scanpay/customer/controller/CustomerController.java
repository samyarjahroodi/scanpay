package org.example.scanpay.customer.controller;

import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.example.scanpay.customer.service.impl.CustomerServiceImpl;
import org.example.scanpay.customer.dto.request.CustomerRegisterRequest;
import org.example.scanpay.customer.dto.response.CustomerResponse;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.qr.entity.QrSession;
import org.example.scanpay.payment.service.impl.PaymentServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class CustomerController {

    private final PaymentServiceImpl paymentService;
    private final CustomerServiceImpl customerService;

    @GetMapping("/session/{qrToken}")
    public QrSession getQrSession(@PathVariable String qrToken) {
        return paymentService.getQrSession(qrToken);
    }

    @PostMapping("/{customerId}/approve/{qrToken}")
    public Payment approvePayment(@PathVariable Long customerId, @PathVariable String qrToken) {
        return paymentService.approvePayment(customerId, qrToken);
    }

}
