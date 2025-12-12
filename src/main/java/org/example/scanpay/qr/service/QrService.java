package org.example.scanpay.qr.service;

import org.example.scanpay.qr.entity.QrSession;

import java.math.BigDecimal;

public interface QrService {
    String generateQr(Long merchantId, BigDecimal amount);

    QrSession getQrSession(String qrToken);

    void deleteQrSession(String qrToken);

}
