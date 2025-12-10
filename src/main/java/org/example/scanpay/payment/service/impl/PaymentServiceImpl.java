package org.example.scanpay.payment.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.common.exception.BadRequestException;
import org.example.scanpay.common.exception.NotFoundException;
import org.example.scanpay.customer.entity.Customer;
import org.example.scanpay.merchant.entity.Merchant;
import org.example.scanpay.payment.entity.TransactionLog;
import org.example.scanpay.payment.repository.TransactionLogRepository;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.payment.enums.PaymentStatus;
import org.example.scanpay.payment.enums.TransactionEventType;
import org.example.scanpay.customer.repository.CustomerRepository;
import org.example.scanpay.merchant.repository.MerchantRepository;
import org.example.scanpay.payment.repository.PaymentRepository;
import org.example.scanpay.payment.service.PaymentService;
import org.example.scanpay.qr.entity.QrSession;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;
    private final TransactionLogRepository transactionLogRepository;
    private final RedisTemplate<String, QrSession> qrSessionRedisTemplate;

    private static final String QR_KEY_PREFIX = "qr:";
    private static final Duration QR_TTL = Duration.ofMinutes(2);
    private final CustomerRepository customerRepository;

    @Override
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

        logTransaction(payment, TransactionEventType.QR_CREATED, "QR generated with token " + token);

        return token;

    }

    @Override
    public QrSession getQrSession(String sessionId) {
        String redisKey = QR_KEY_PREFIX + sessionId;
        QrSession session = qrSessionRedisTemplate.opsForValue().get(redisKey);
        if (session == null) {
            throw new IllegalArgumentException("QR session expired or not valid.");
        }

        return session;

    }

    @Override
    public Payment approvePayment(Long customerId, String sessionId) {

        String redisKey = QR_KEY_PREFIX + sessionId;
        QrSession session = qrSessionRedisTemplate.opsForValue().get(redisKey);

        if (session == null) {
            throw new NotFoundException("Payment not found for QR token: " + sessionId);
        }

        Payment payment = paymentRepository.findByQrToken(sessionId)
                .orElseThrow(() -> new NotFoundException("Payment not found for QR token: " + sessionId));

        coreFunction(payment, customerId);

        logTransaction(payment, TransactionEventType.PAYMENT_CONFIRMED, "Payment confirmed via QR");

        qrSessionRedisTemplate.delete(redisKey);

        return payment;
    }

    @Override
    public void logTransaction(Payment payment, TransactionEventType eventType, String metadata) {
        TransactionLog log = new TransactionLog();
        log.setPayment(payment);
        log.setEventType(eventType);
        log.setEventTimestamp(LocalDateTime.now());
        log.setMetadata(metadata);
        transactionLogRepository.save(log);

    }

    @Override
    public Payment getPaymentByToken(String qrToken) {
        return paymentRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }

    private void coreFunction(Payment payment, Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        BigDecimal amount = payment.getAmount();
        Merchant merchant = payment.getMerchant();

        if (customer.getWalletBalance().compareTo(payment.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        //deduct money
        customer.setWalletBalance(customer.getWalletBalance().subtract(amount));
        customerRepository.save(customer);

        //add money
        if (merchant.getWalletBalance() == null) {
            merchant.setWalletBalance(BigDecimal.ZERO);
        }
        merchant.setWalletBalance(merchant.getWalletBalance().add(amount));
        merchantRepository.save(merchant);

        //update payment
        payment.setStatus(PaymentStatus.PAID);
        payment.setCustomer(customer);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

    }


}
