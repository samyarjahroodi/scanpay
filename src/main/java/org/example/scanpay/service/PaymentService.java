package org.example.scanpay.service;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.entity.Merchant;
import org.example.scanpay.entity.Payment;
import org.example.scanpay.entity.QrSession;
import org.example.scanpay.entity.TransactionLog;
import org.example.scanpay.enums.PaymentStatus;
import org.example.scanpay.enums.TransactionEventType;
import org.example.scanpay.repository.MerchantRepository;
import org.example.scanpay.repository.PaymentRepository;
import org.example.scanpay.repository.TransactionLogRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;
    private final TransactionLogRepository transactionLogRepository;
    private final RedisTemplate<String, QrSession> qrSessionRedisTemplate;

    private static final String QR_KEY_PREFIX = "qr:";
    private static final Duration QR_TTL = Duration.ofMinutes(2);


    public String generateQr(Long merchantId, BigDecimal amount) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new IllegalArgumentException("Merchant not found" + merchantId));


        Payment payment = new Payment();
        payment.setMerchant(merchant);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        String token = UUID.randomUUID().toString();

        payment.setQrToken(token);
        paymentRepository.save(payment);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireAt = now.plus(QR_TTL);

        QrSession qrSession = new QrSession(
                payment.getPaymentId(),
                merchant.getMerchantId(),
                amount,
                token,
                now,
                expireAt
        );

        String redisKey = QR_KEY_PREFIX + token;
        qrSessionRedisTemplate.opsForValue().set(redisKey, qrSession, QR_TTL);

        logTransaction(payment, TransactionEventType.QR_CREATED,"QR generated with token " + token);

        return token;

    }

    public QrSession getQrSession(String sessionId) {
        String redisKey= QR_KEY_PREFIX + sessionId;
        QrSession session = qrSessionRedisTemplate.opsForValue().get(redisKey);
        if (session == null) {
            throw new IllegalArgumentException("QR session expired or not valid.");
        }

        return session;

    }

    public Payment approvePayment(Long customerId, String sessionId) {
        String redisKey= QR_KEY_PREFIX + sessionId;
        QrSession session = qrSessionRedisTemplate.opsForValue().get(redisKey);

        if (session == null) {
            throw new IllegalArgumentException("Payment not found for QR token: " + sessionId);
        }

        Payment payment = paymentRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for QR token: " + sessionId));

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        payment= paymentRepository.save(payment);

        logTransaction(payment,TransactionEventType.PAYMENT_CONFIRMED,"Payment confirmed via QR");

        return payment;
    }

    public void logTransaction(Payment payment, TransactionEventType eventType, String metadata) {
        TransactionLog log = new TransactionLog();
        log.setPayment(payment);
        log.setEventType(eventType);
        log.setEventTimestamp(LocalDateTime.now());
        log.setMetadata(metadata);
        transactionLogRepository.save(log);

    }

    public Payment getPaymentByToken(String qrToken) {
        return paymentRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

}
