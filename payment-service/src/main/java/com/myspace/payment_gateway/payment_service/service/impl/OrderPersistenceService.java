package com.myspace.payment_gateway.payment_service.service.impl;

import com.myspace.payment_gateway.commonlib.enums.EventAggregateType;
import com.myspace.payment_gateway.payment_service.dto.request.CreateOrderRequest;
import com.myspace.payment_gateway.payment_service.dto.response.OrderResponse;
import com.myspace.payment_gateway.payment_service.entity.OrderRecord;
import com.myspace.payment_gateway.payment_service.mapper.OrderMapper;
import com.myspace.payment_gateway.payment_service.outbox.OutboxEventPublisher;
import com.myspace.payment_gateway.payment_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderPersistenceService {

    private final OrderRepository orderRepository;
    private final OutboxEventPublisher outboxEventPublisher;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse persistOrder(UUID merchantId, CreateOrderRequest orderRequest, UUID customerId, int defaultExpiryMinutes) {
        OrderRecord orderRecord = OrderRecord.builder()
                .merchantId(merchantId)
                .amount(orderRequest.amount())
                .receipt(orderRequest.receipt())
                .notes(orderRequest.notes())
                .customerId(customerId)
                .expiresAt(orderRequest.expiresAt() != null ? orderRequest.expiresAt() : LocalDateTime.now().plusMinutes(defaultExpiryMinutes))
                .build();

        orderRecord = orderRepository.save(orderRecord);
        // Sending outbox
        outboxEventPublisher.publish(
                EventAggregateType.ORDER,
                orderRecord.getId(),
                "ORDER_CREATED",
                Map.of("orderId", orderRecord.getId(),
                        "merchantId", orderRecord.getMerchantId(),
                        "orderStatus", orderRecord.getOrderStatus().name(),
                        "amountUnits", orderRecord.getAmount().getAmountUnits(),
                        "amountCurrency", orderRecord.getAmount().getCurrency()
                )
        );
        return orderMapper.toOrderResponse(orderRecord);
    }
}
