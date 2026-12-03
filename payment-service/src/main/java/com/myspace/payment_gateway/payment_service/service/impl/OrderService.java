package com.myspace.payment_gateway.payment_service.service.impl;


import com.myspace.payment_gateway.commonlib.dto.FindOrCreateCustomerRequest;
import com.myspace.payment_gateway.commonlib.enums.EventAggregateType;
import com.myspace.payment_gateway.commonlib.enums.OrderStatus;
import com.myspace.payment_gateway.commonlib.exceptions.BusinessRuleViolationException;
import com.myspace.payment_gateway.commonlib.exceptions.DuplicateResourceException;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.payment_service.client.CustomerServiceClient;
import com.myspace.payment_gateway.payment_service.dto.request.CreateOrderRequest;
import com.myspace.payment_gateway.payment_service.dto.response.OrderResponse;
import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;
import com.myspace.payment_gateway.payment_service.entity.OrderRecord;
import com.myspace.payment_gateway.payment_service.entity.Payment;
import com.myspace.payment_gateway.payment_service.mapper.OrderMapper;
import com.myspace.payment_gateway.payment_service.mapper.PaymentMapper;
import com.myspace.payment_gateway.payment_service.outbox.OutboxEventPublisher;
import com.myspace.payment_gateway.payment_service.repository.OrderRepository;
import com.myspace.payment_gateway.payment_service.repository.PaymentRepository;
import com.myspace.payment_gateway.payment_service.service.IOrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@CircuitBreaker(name = "merchant-service")
@Retry(name = "merchant-service")
public class OrderService implements IOrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final CustomerServiceClient customerServiceClient;
    private final OutboxEventPublisher outboxEventPublisher;
    private final OrderPersistenceService orderPersistenceService;

    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultExpiryMinutes;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public OrderResponse create(UUID merchantId, CreateOrderRequest orderRequest) {
        if (orderRequest.receipt() != null && orderRepository.existsByMerchantIdAndReceipt(merchantId, orderRequest.receipt())) {
            throw new DuplicateResourceException("ORDER_RECEIPT_DUPLICATE", "Order with receipt already exists");
        }
        UUID customerId = null;

        if (orderRequest.customer() != null) {
            customerId = customerServiceClient.findOrCreateCustomer(
                    new FindOrCreateCustomerRequest(
                            merchantId,
                            orderRequest.customer().name(),
                            orderRequest.customer().email(),
                            orderRequest.customer().phone()
                    )
            );
        }
        return orderPersistenceService.persistOrder(merchantId, orderRequest, customerId, defaultExpiryMinutes);
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository
                .findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", orderId));
        return orderMapper.toOrderResponse(orderRecord);
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository
                .findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", orderId));
        if (orderRecord.getOrderStatus().equals(OrderStatus.CANCELED) || orderRecord.getOrderStatus().equals(OrderStatus.PAID)) {
            throw new BusinessRuleViolationException("NON_CANCELLABLE_ORDER", "Cannot cancel an order with status: " + orderRecord.getOrderStatus());
        }
        orderRecord.setOrderStatus(OrderStatus.CANCELED);
        orderRecord = orderRepository.save(orderRecord);
        outboxEventPublisher.publish(
                EventAggregateType.ORDER,
                orderRecord.getId(),
                "ORDER_CANCELLED",
                Map.of("orderId", orderRecord.getId(),
                        "merchantId", orderRecord.getMerchantId(),
                        "orderStatus", orderRecord.getOrderStatus().name(),
                        "amountUnits", orderRecord.getAmount().getAmountUnits(),
                        "amountCurrency", orderRecord.getAmount().getCurrency()
                )
        );
        return orderMapper.toOrderResponse(orderRecord);
    }

    @Override
    public List<PaymentResponse> getByMerchantId(UUID merchantId, UUID orderId) {
        orderRepository
                .findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", orderId));

        List<Payment> paymentList = paymentRepository.findByOrderRecord_Id(orderId);

        return paymentMapper.toPaymentResponse(paymentList);
    }
}
