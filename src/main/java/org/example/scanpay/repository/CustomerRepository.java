package org.example.scanpay.repository;

import org.example.scanpay.entity.TransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<TransactionLog, Long> {

}
