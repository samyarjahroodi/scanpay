package org.example.scanpay.payment.service;

import org.apache.coyote.BadRequestException;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.payment.enums.TransactionEventType;
import org.example.scanpay.qr.entity.QrSession;

import java.math.BigDecimal;

public interface PaymentService {
    String generateQr(Long merchantId, BigDecimal amount);

    QrSession getQrSession(String sessionId);

    Payment approvePayment(Long customerId, String sessionId) throws BadRequestException;

    void logTransaction(Payment payment, TransactionEventType eventType, String metadata);

    Payment getPaymentByToken(String qrToken);

}
