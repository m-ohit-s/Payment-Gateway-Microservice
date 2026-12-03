package com.myspace.payment_gateway.merchant_service.repository;

import com.myspace.payment_gateway.merchant_service.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmailAndTokenVersion(String email, Long tokenVersion);

    @Query("SELECT au.tokenVersion FROM AppUser au WHERE au.merchant.id = :merchantId")
    Optional<Long> findTokenByMerchantId(UUID merchantId);
}
