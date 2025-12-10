package org.example.scanpay.auth.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.scanpay.auth.dto.request.LoginRequest;
import org.example.scanpay.auth.dto.response.LoginResponse;
import org.example.scanpay.auth.service.AuthService;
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
@RequestMapping("/api/Auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/customer/login")
    public LoginResponse loginCustomer(@RequestBody @Valid LoginRequest req) {
        return authService.loginCustomer(req);
    }


    @PostMapping("/merchant/login")
    public LoginResponse loginMerchant(@RequestBody @Valid LoginRequest req) {
        return authService.loginMerchant(req);
    }

    @PostMapping("/customer/register")
    public CustomerResponse registerCustomer(@RequestBody @Valid CustomerRegisterRequest req) {
        return authService.registerCustomer(req);
    }

    @PostMapping("/register")
    public MerchantResponse register(@RequestBody @Valid MerchantRegisterRequest req) {
        return authService.registerMerchant(req);
    }

}
