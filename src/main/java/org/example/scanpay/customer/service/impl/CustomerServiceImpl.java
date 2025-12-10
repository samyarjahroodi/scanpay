package org.example.scanpay.customer.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.customer.repository.CustomerRepository;
import org.example.scanpay.customer.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
}
