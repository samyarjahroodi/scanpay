package org.example.scanpay.qr.controller;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.common.response.ApiResponse;
import org.example.scanpay.qr.dto.request.GenerateQrRequest;
import org.example.scanpay.qr.dto.response.GenerateQrResponse;
import org.example.scanpay.qr.entity.QrSession;
import org.example.scanpay.qr.service.QrService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/qr")
@Validated
public class QrController {

    private final QrService qrService;

    /**
     * Generate QR token for a merchant
     */
    @PostMapping("/generate")
    public ApiResponse<GenerateQrResponse> generateQr(@RequestBody @Validated GenerateQrRequest request) {

        String token = qrService.generateQr(request.getMerchantId(), request.getAmount());

        return ApiResponse.success(new GenerateQrResponse(token, "QR generated successfully"));
    }

    /**
     * Get QR session from Redis (customer scans it)
     */
    @GetMapping("/{qrToken}")
    public ApiResponse<QrSession> getQrSession(@PathVariable String qrToken) {
        return ApiResponse.success(qrService.getQrSession(qrToken));
    }
}
