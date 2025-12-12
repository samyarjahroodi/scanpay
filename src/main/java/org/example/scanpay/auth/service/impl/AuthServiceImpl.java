package org.example.scanpay.auth.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.scanpay.auth.dto.request.LoginRequest;
import org.example.scanpay.auth.dto.response.LoginResponse;
import org.example.scanpay.auth.enums.Role;
import org.example.scanpay.auth.service.AuthService;
import org.example.scanpay.common.exception.DuplicateResourceException;
import org.example.scanpay.common.exception.UnauthorizedException;
import org.example.scanpay.customer.dto.request.CustomerRegisterRequest;
import org.example.scanpay.customer.dto.response.CustomerResponse;
import org.example.scanpay.customer.entity.Customer;
import org.example.scanpay.customer.repository.CustomerRepository;
import org.example.scanpay.merchant.dto.request.MerchantRegisterRequest;
import org.example.scanpay.merchant.dto.response.MerchantResponse;
import org.example.scanpay.merchant.entity.Merchant;
import org.example.scanpay.merchant.repository.MerchantRepository;
import org.example.scanpay.utils.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {
    private final CustomerRepository customerRepository;
    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;


    @Override
    public LoginResponse loginCustomer(LoginRequest req) {
        Customer customer = customerRepository.findByPhoneNumber(req.getIdentifier())
                .orElseThrow(() -> new UnauthorizedException("Invalid phone or password"));

        if (!passwordEncoder.matches(req.getPassword(), customer.getPassword())) {
            throw new UnauthorizedException("Invalid phone or password");
        }

        String token = jwtService.generateToken(
                customer.getId().toString(),
                "CUSTOMER"
        );

        return new LoginResponse(token, customer.getId(), customer.getName(), Role.ROLE_CUSTOMER);
    }

    @Override
    public LoginResponse loginMerchant(LoginRequest req) {
        String input = req.getIdentifier();
        Merchant merchant;

        if (isEmail(input)) {
            merchant = merchantRepository.findByPhoneNumber(req.getIdentifier())
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        } else {
            merchant = merchantRepository.findByPhoneNumber(input)
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        }


        if (!passwordEncoder.matches(req.getPassword(), merchant.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        String token = jwtService.generateToken(
                merchant.getMerchantId().toString(),
                "MERCHANT"
        );

        return new LoginResponse(token, merchant.getMerchantId(), merchant.getName(), Role.ROLE_MERCHANT);
    }

    private boolean isEmail(String input) {
        return input.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    }

    @Override
    @Transactional
    public CustomerResponse registerCustomer(CustomerRegisterRequest req) {
        //check duplicate phone number
        if (customerRepository.findByPhoneNumber(req.getPhoneNumber()).isPresent()) {
            throw new DuplicateResourceException("Phone number already registered");
        }
        Customer customer = new Customer();
        customer.setName(req.getName());
        customer.setPhoneNumber(req.getPhoneNumber());
        customer.setPassword(passwordEncoder.encode(req.getPassword()));
        customer = customerRepository.save(customer);
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhoneNumber(),
                customer.getWalletBalance()
        );
    }

    @Override
    @Transactional
    public MerchantResponse registerMerchant(MerchantRegisterRequest req) {
        if (req == null) {
            throw new NullPointerException("Merchant register request cannot be null");
        }
        Merchant merchant = new Merchant();
        merchant.setName(req.getName());
        merchant.setEmail(req.getEmail());
        merchant.setPhoneNumber(req.getPhoneNumber());
        merchant.setPasswordHash(passwordEncoder.encode(req.getPassword()));

        merchantRepository.save(merchant);

        return new MerchantResponse(
                merchant.getMerchantId(),
                merchant.getName(),
                merchant.getEmail(),
                merchant.getPhoneNumber(),
                merchant.getCreatedAt()
        );
    }
}
