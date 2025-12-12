package org.example.scanpay.payment.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.common.audit.service.AuditLogService;
import org.example.scanpay.common.exception.BadRequestException;
import org.example.scanpay.common.exception.NotFoundException;
import org.example.scanpay.customer.entity.Customer;
import org.example.scanpay.customer.repository.CustomerRepository;
import org.example.scanpay.merchant.entity.Merchant;
import org.example.scanpay.merchant.repository.MerchantRepository;
import org.example.scanpay.payment.entity.Payment;
import org.example.scanpay.payment.enums.PaymentStatus;
import org.example.scanpay.payment.repository.PaymentRepository;
import org.example.scanpay.payment.service.PaymentService;
import org.example.scanpay.qr.entity.QrSession;
import org.example.scanpay.qr.service.QrService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private static final Logger log =
            LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final QrService qrService;
    private final AuditLogService auditLogService;
    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;
    private final CustomerRepository customerRepository;


    @Transactional
    @Override
    public Payment approvePayment(Long customerId, String qrToken) {
        log.info("Customer {} is approving payment {}", customerId, qrToken);

        QrSession qrSession = qrService.getQrSession(qrToken);
        Payment payment = paymentRepository.findByQrToken(qrToken).
                orElseThrow(() -> new NotFoundException("Payment not found"));

        //Idempotency check: prevent double-processing
        if (payment.getStatus() == PaymentStatus.PAID) {
            log.warn("Payment {} already approved", payment.getPaymentId());
            throw new BadRequestException("Payment already approved");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found with id: " + customerId));

        Merchant merchant = merchantRepository.findById(qrSession.getMerchantId())
                .orElseThrow(() -> new NotFoundException("Merchant not found with id: " + qrSession.getMerchantId()));

        log.warn("Insufficient balance for customer {}", customerId);
        if (customer.getWalletBalance() == null) {
            throw new BadRequestException("Customer wallet not initialized");
        }

        if (customer.getWalletBalance().compareTo(payment.getAmount()) < 0) {
            log.warn("Insufficient balance for customer {}", customerId);

            auditLogService.log(
                    "PAYMENT_APPROVED",
                    "CUSTOMER",
                    customerId,
                    "PAYMENT",
                    payment.getPaymentId().toString(),
                    "FAILED",
                    "Insufficient balance"
            );


            throw new BadRequestException("Insufficient balance");
        }

        // Transfer money: debit customer, credit merchant
        customer.setWalletBalance(customer.getWalletBalance().subtract(payment.getAmount()));

        if (merchant.getWalletBalance() == null) {
            merchant.setWalletBalance(payment.getAmount());
        } else {
            merchant.setWalletBalance(merchant.getWalletBalance().add(payment.getAmount()));
        }

        // Update payment status
        payment.setStatus(PaymentStatus.PAID);
        payment.setCustomer(customer);
        payment.setPaidAt(LocalDateTime.now());

        customerRepository.save(customer);
        merchantRepository.save(merchant);
        paymentRepository.save(payment);

        auditLogService.log(
                "PAYMENT_APPROVED",
                "CUSTOMER",
                customerId,
                "PAYMENT",
                payment.getPaymentId().toString(),
                "SUCCESS",
                "Payment confirmed via QR"
        );

        qrService.deleteQrSession(qrToken);

        log.info("Payment {} approved successfully", payment.getPaymentId());

        return payment;

    }

    @Override
    public Payment getPaymentByToken(String qrToken) {
        return paymentRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }


}
