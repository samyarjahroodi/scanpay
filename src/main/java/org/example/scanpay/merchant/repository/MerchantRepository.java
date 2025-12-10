package org.example.scanpay.merchant.repository;

import org.example.scanpay.customer.entity.Customer;
import org.example.scanpay.merchant.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    Optional<Merchant> findByPhoneNumber(String phoneNumber);

    Optional<Merchant> findByEmail(String email);

}
