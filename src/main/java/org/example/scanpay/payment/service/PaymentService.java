package org.example.scanpay.payment.service;

import org.apache.coyote.BadRequestException;
import org.example.scanpay.payment.entity.Payment;

public interface PaymentService {
    Payment approvePayment(Long customerId, String sessionId) throws BadRequestException;

    Payment getPaymentByToken(String qrToken);

}
