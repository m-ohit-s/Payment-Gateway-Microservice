package com.myspace.payment_gateway.merchant_service.repository;

import com.myspace.payment_gateway.merchant_service.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    Optional<Customer> findByMerchant_IdOrEmail(UUID merchantId, String email);
}
