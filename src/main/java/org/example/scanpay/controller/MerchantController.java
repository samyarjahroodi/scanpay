package org.example.scanpay.controller;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant")
public class MerchantController {
    private final PaymentService paymentService;

    @PostMapping("/{merchantId}/generate-qr")
    public Map<String, String> generateQr(@PathVariable Long merchantId, @RequestParam BigDecimal amount) {
        String qrToken = paymentService.generateQr(merchantId, amount);
        return Map.of("qr_token", qrToken,
                "qrUrl","https://your-domain.com/pay/" + qrToken);
    }
}
