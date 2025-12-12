package org.example.scanpay.customer.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.customer.repository.CustomerRepository;
import org.example.scanpay.customer.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private static final Logger log =
            LoggerFactory.getLogger(CustomerServiceImpl.class);
}
