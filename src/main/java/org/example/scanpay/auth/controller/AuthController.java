package org.example.scanpay.auth.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.scanpay.auth.dto.request.LoginRequest;
import org.example.scanpay.auth.dto.response.LoginResponse;
import org.example.scanpay.auth.service.AuthService;
import org.example.scanpay.common.response.ApiResponse;
import org.example.scanpay.customer.dto.request.CustomerRegisterRequest;
import org.example.scanpay.customer.dto.response.CustomerResponse;
import org.example.scanpay.merchant.dto.request.MerchantRegisterRequest;
import org.example.scanpay.merchant.dto.response.MerchantResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/customer/login")
    public ApiResponse<LoginResponse> loginCustomer(@RequestBody @Valid LoginRequest req) {
        return ApiResponse.success(authService.loginCustomer(req));
    }


    @PostMapping("/merchant/login")
    public ApiResponse<LoginResponse> loginMerchant(@RequestBody @Valid LoginRequest req) {
        return ApiResponse.success(authService.loginMerchant(req));
    }

    @PostMapping("/customer/register")
    public ApiResponse<CustomerResponse> registerCustomer(@RequestBody @Valid CustomerRegisterRequest req) {
        return ApiResponse.success(authService.registerCustomer(req));
    }

    @PostMapping("/merchant/register")
    public ApiResponse<MerchantResponse> registerMerchant(@RequestBody @Valid MerchantRegisterRequest req) {
        return ApiResponse.success(authService.registerMerchant(req));
    }

}
