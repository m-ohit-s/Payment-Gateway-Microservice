package com.myspace.payment_gateway.operations_service.repository;

import com.myspace.payment_gateway.commonlib.enums.OutboxStatus;
import com.myspace.payment_gateway.operations_service.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
