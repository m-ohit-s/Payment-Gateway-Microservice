package com.myspace.payment_gateway.merchant_service.repository;

import com.myspace.payment_gateway.merchant_service.entity.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    Optional<Customer> findByMerchant_IdAndEmail(UUID merchantId, String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Customer c WHERE c.merchant.id = :merchantId AND c.email = :email")
    Optional<Customer> findByMerchant_IdAndEmailForUpdate(UUID merchantId, String email);
}
