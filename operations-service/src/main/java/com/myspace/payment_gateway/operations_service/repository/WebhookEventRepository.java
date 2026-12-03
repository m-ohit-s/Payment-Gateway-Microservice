package com.myspace.payment_gateway.operations_service.repository;

import com.myspace.payment_gateway.operations_service.entity.WebhookEvent;
import com.myspace.payment_gateway.commonlib.enums.WebhookEventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {
    List<WebhookEvent> findByStatusAndNextRetryAtBefore(WebhookEventStatus webhookEventStatus, LocalDateTime now);
}
