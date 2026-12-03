package com.myspace.payment_gateway.operations_service.repository;

import com.myspace.payment_gateway.operations_service.entity.Settlement;
import com.myspace.payment_gateway.commonlib.enums.SettlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    List<Settlement> findByStatus(SettlementStatus status);

    List<Settlement> findByStatusAndCreatedAtBefore(SettlementStatus settlementStatus, LocalDateTime globalWindow);
}
