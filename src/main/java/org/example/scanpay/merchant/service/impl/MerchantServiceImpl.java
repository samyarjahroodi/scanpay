package org.example.scanpay.merchant.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.scanpay.merchant.repository.MerchantRepository;
import org.example.scanpay.merchant.service.MerchantService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository merchantRepository;


}
