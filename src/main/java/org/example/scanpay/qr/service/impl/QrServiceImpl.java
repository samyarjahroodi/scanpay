package org.example.scanpay.qr.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.common.audit.service.AuditLogService;
import org.example.scanpay.common.exception.BadRequestException;
import org.example.scanpay.common.exception.NotFoundException;
import org.example.scanpay.merchant.entity.Merchant;
import org.example.scanpay.merchant.repository.MerchantRepository;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.payment.enums.PaymentStatus;
import org.example.scanpay.payment.repository.PaymentRepository;
import org.example.scanpay.qr.entity.QrSession;
import org.example.scanpay.qr.service.QrService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class QrServiceImpl implements QrService {

    private static final Logger log =
            LoggerFactory.getLogger(QrServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;
    private final AuditLogService auditLogService;
    private final RedisTemplate<String, QrSession> qrSessionRedisTemplate;

    private static final String QR_KEY_PREFIX = "qr:";
    private static final Duration QR_TTL = Duration.ofMinutes(2);

    /**
     * Generate QR token linked with a Payment + Merchant.
     */
    @Override
    public String generateQr(Long merchantId, BigDecimal amount) {
        log.info("Generating QR for merchant {} with amount {}", merchantId, amount);

        // Validate merchant
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new NotFoundException("Merchant not found: " + merchantId));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid amount");
        }

        // Create Payment
        Payment payment = new Payment();
        payment.setMerchant(merchant);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        String qrToken = UUID.randomUUID().toString();

        payment.setQrToken(qrToken);
        paymentRepository.save(payment);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plus(QR_TTL);

        QrSession qrSession = new QrSession(
                payment.getPaymentId(),
                merchant.getMerchantId(),
                amount,
                qrToken,
                now,
                expiresAt
        );

        auditLogService.log(
                "QR_GENERATED",
                "MERCHANT",
                merchantId,
                "QR",
                qrToken,
                "SUCCESS",
                "QR generated for amount " + amount
        );

        log.info("QR {} generated successfully", qrToken);

        String redisKey = QR_KEY_PREFIX + qrToken;
        qrSessionRedisTemplate.opsForValue().set(redisKey, qrSession, QR_TTL);


        return qrToken;
    }

    /**
     * Retrieve QR session from Redis.
     */
    @Override
    @Transactional(readOnly = true)
    public QrSession getQrSession(String qrToken) {

        String redisKey = QR_KEY_PREFIX + qrToken;

        QrSession session = qrSessionRedisTemplate.opsForValue().get(redisKey);

        if (session == null) {
            throw new NotFoundException("QR token expired or invalid: " + qrToken);
        }

        // Validate time
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            qrSessionRedisTemplate.delete(redisKey);
            throw new BadRequestException("QR code expired");
        }

        return session;
    }

    /**
     * Delete QR session after payment approval.
     */
    @Override
    public void deleteQrSession(String qrToken) {
        String redisKey = QR_KEY_PREFIX + qrToken;
        qrSessionRedisTemplate.delete(redisKey);
    }
}
