package org.example.scanpay.merchant.controller;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.merchant.service.impl.MerchantServiceImpl;
import org.example.scanpay.payment.service.impl.PaymentServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant")
public class MerchantController {
    private final PaymentServiceImpl paymentService;
    private final MerchantServiceImpl merchantService;

    @PostMapping("/{merchantId}/generate-qr")
    public Map<String, String> generateQr(@PathVariable Long merchantId, @RequestParam BigDecimal amount) {
        String qrToken = paymentService.generateQr(merchantId, amount);
        return Map.of("qr_token", qrToken,
                "qrUrl", "https://your-domain.com/pay/" + qrToken);
    }
}
