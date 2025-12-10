package org.example.scanpay.auth.service;

import org.example.scanpay.auth.dto.request.LoginRequest;
import org.example.scanpay.auth.dto.response.LoginResponse;
import org.example.scanpay.customer.dto.request.CustomerRegisterRequest;
import org.example.scanpay.customer.dto.response.CustomerResponse;
import org.example.scanpay.merchant.dto.request.MerchantRegisterRequest;
import org.example.scanpay.merchant.dto.response.MerchantResponse;

public interface AuthService {
    LoginResponse loginCustomer(LoginRequest req);

    LoginResponse loginMerchant(LoginRequest req);

    CustomerResponse registerCustomer(CustomerRegisterRequest req);

    MerchantResponse registerMerchant(MerchantRegisterRequest req);
}
