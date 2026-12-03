package com.myspace.payment_gateway.merchant_service.repository;

import com.myspace.payment_gateway.commonlib.enums.MerchantStatus;
import com.myspace.payment_gateway.merchant_service.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    boolean existsByEmailIgnoreCase(String email);

    List<Merchant> findByMerchantStatus(MerchantStatus merchantStatus);
}
