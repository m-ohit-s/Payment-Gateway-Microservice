package com.myspace.payment_gateway.payment_service.saga;

import com.myspace.payment_gateway.commonlib.enums.EventAggregateType;
import com.myspace.payment_gateway.commonlib.enums.OrderStatus;
import com.myspace.payment_gateway.commonlib.enums.PaymentEvent;
import com.myspace.payment_gateway.commonlib.enums.PaymentStatus;
import com.myspace.payment_gateway.commonlib.exceptions.BusinessRuleViolationException;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.payment_service.dto.request.PaymentInitRequest;
import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;
import com.myspace.payment_gateway.payment_service.entity.OrderRecord;
import com.myspace.payment_gateway.payment_service.entity.Payment;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentResult;
import com.myspace.payment_gateway.payment_service.mapper.PaymentMapper;
import com.myspace.payment_gateway.payment_service.outbox.OutboxEventPublisher;
import com.myspace.payment_gateway.payment_service.repository.OrderRepository;
import com.myspace.payment_gateway.payment_service.repository.PaymentRepository;
import com.myspace.payment_gateway.payment_service.service.impl.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentAuthorizationRecorder {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentTransitionService paymentTransitionService;
    private final OutboxEventPublisher eventPublisher;
    private final PaymentMapper paymentMapper;

    @Transactional
    public Payment recordPayment(UUID merchantId, PaymentInitRequest paymentInitRequest, String idempotencyKey) {
//        OrderRecord order = orderRepository.findByIdAndMerchantId(paymentInitRequest.orderId(), merchantId)
//                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", paymentInitRequest.orderId()));
        OrderRecord order = orderRepository.findByIdAndMerchantIdForUpdate(paymentInitRequest.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", paymentInitRequest.orderId()));

        if (!order.getOrderStatus().equals(OrderStatus.CREATED) && !order.getOrderStatus().equals(OrderStatus.ATTEMPTED)) {
            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE", "order cannot be initiated with status: " + order.getOrderStatus());
        }
        order.setOrderStatus(OrderStatus.ATTEMPTED);
        order.setAttempts(order.getAttempts() + 1);

        Payment payment = Payment.builder()
                .orderRecord(order)
                .merchantId(merchantId)
                .amount(order.getAmount())
                .status(PaymentStatus.CREATED)
                .method(paymentInitRequest.paymentMethod())
                .idempotencyKey(idempotencyKey == null ? UUID.randomUUID().toString() : idempotencyKey)
                .methodDetails(paymentInitRequest.methodDetails())
                .build();
        payment = paymentRepository.save(payment);
        paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_ATTEMPT);
        return payment;
    }

    @Transactional
    public PaymentResponse compensateAuthorizationFailure(UUID paymentId, String errorCode, String errorDescription) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new ResourceNotFoundException("PAYMENT", paymentId));
        paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
        payment.setErrorCode(errorCode);
        payment.setErrorDescription(errorDescription);
        payment = paymentRepository.save(payment);

        publishStatusEvent(payment, "PAYMENT_AUTHORIZATION_COMPENSATED");
        return paymentMapper.toPaymentResponse(payment);
    }

    @Transactional
    public PaymentResponse applyGatewayResult(UUID paymentId, PaymentResult paymentResult) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new ResourceNotFoundException("PAYMENT", paymentId));
        switch (paymentResult) {
            case PaymentResult.Failure failure -> {
                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationRef());
            case PaymentResult.Success success -> payment.setBankReferenceNumber(success.bankReference());
        }
        payment = paymentRepository.save(payment);
        publishStatusEvent(payment, "PAYMENT_CREATED");
        return paymentMapper.toPaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public Optional<PaymentResponse> findExistingAttempt(UUID merchantId, String idempotencyKey) {
        return paymentRepository.findByMerchantIdAndIdempotencyKey(merchantId, idempotencyKey)
                .map(paymentMapper::toPaymentResponse);
    }

    private void publishStatusEvent(Payment payment, String eventType) {
        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), eventType,
                Map.of("orderId", payment.getOrderRecord().getId(),
                        "merchantId", payment.getMerchantId(),
                        "paymentStatus", payment.getStatus(),
                        "amountUnits", payment.getAmount().getAmountUnits(),
                        "amountCurrency", payment.getAmount().getCurrency(),
                        "paymentMethod", payment.getMethod()
                )
        );
    }
}
