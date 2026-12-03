package com.myspace.payment_gateway.payment_service.service.impl;

import com.myspace.payment_gateway.commonlib.enums.EventAggregateType;
import com.myspace.payment_gateway.commonlib.enums.OrderStatus;
import com.myspace.payment_gateway.commonlib.enums.PaymentEvent;
import com.myspace.payment_gateway.commonlib.enums.PaymentStatus;
import com.myspace.payment_gateway.commonlib.exceptions.ResourceNotFoundException;
import com.myspace.payment_gateway.payment_service.dto.request.PaymentInitRequest;
import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;
import com.myspace.payment_gateway.payment_service.entity.OrderRecord;
import com.myspace.payment_gateway.payment_service.entity.Payment;
import com.myspace.payment_gateway.payment_service.gateway.PaymentGatewayRouter;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentRequest;
import com.myspace.payment_gateway.payment_service.gateway.dto.PaymentResult;
import com.myspace.payment_gateway.payment_service.mapper.PaymentMapper;
import com.myspace.payment_gateway.payment_service.outbox.OutboxEventPublisher;
import com.myspace.payment_gateway.payment_service.repository.OrderRepository;
import com.myspace.payment_gateway.payment_service.repository.PaymentRepository;
import com.myspace.payment_gateway.payment_service.saga.PaymentAuthorizationRecorder;
import com.myspace.payment_gateway.payment_service.service.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService implements IPaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;
    private final OutboxEventPublisher outboxEventPublisher;
    private final PaymentAuthorizationRecorder paymentAuthorizationRecorder;

    @Override
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest paymentInitRequest, String idempotencyKey) {
        if (idempotencyKey != null) {
            var existing = paymentAuthorizationRecorder.findExistingAttempt(merchantId, idempotencyKey);
            if (existing.isPresent()) {
                log.info("Idempotency Replay for payment id : {}", existing.get().id());
                return existing.get();
            }
        }
        Payment payment = paymentAuthorizationRecorder.recordPayment(merchantId, paymentInitRequest, idempotencyKey);

        PaymentRequest paymentRequest = new PaymentRequest(
                payment.getId(),
                merchantId,
                paymentInitRequest.orderId(),
                payment.getAmount(),
                paymentInitRequest.paymentMethod(),
                paymentInitRequest.methodDetails()
        );

        PaymentResult result;
        try {
            result = paymentGatewayRouter.initiate(paymentRequest);
        } catch (Exception e) {
            return paymentAuthorizationRecorder.compensateAuthorizationFailure(
                    payment.getId(), "PAYMENT_GATEWAY_ROUTER_UNREACHABLE", e.getMessage()
            );
        }
        return paymentAuthorizationRecorder.applyGatewayResult(payment.getId(), result);
    }

    @Override
    @Transactional
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
//        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
//                .orElseThrow(() -> new ResourceNotFoundException("PAYMENT_NOT_FOUND", paymentId));

        Payment payment = paymentRepository.findByIdAndMerchantIdForUpdate(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("PAYMENT_NOT_FOUND", paymentId));

        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);
        switch (paymentResult) {
            case PaymentResult.Failure failure -> {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Pending _ -> paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            case PaymentResult.Success _ -> {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(LocalDateTime.now());
            }
        }
        // OUTBOX PATTERN
        outboxEventPublisher.publish(
                EventAggregateType.PAYMENT,
                payment.getId(),
                "PAYMENT_STATUS_CHANGED",
                Map.of("orderId", payment.getOrderRecord().getId(),
                        "paymentId", payment.getId(),
                        "merchantId", merchantId.toString(),
                        "orderStatus", payment.getOrderRecord().getOrderStatus().name(),
                        "paymentStatus",payment.getStatus().name(),
                        "amountUnits", payment.getOrderRecord().getAmount().getAmountUnits(),
                        "amountCurrency", payment.getOrderRecord().getAmount().getCurrency()
                )
        );
        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID id, boolean approve, String bankRef, String errorCode, String errorDescription) {

//        Payment payment = paymentRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("PAYMENT", id));

        Payment payment = paymentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("PAYMENT", id));

        if (!payment.getStatus().equals(PaymentStatus.AUTHORIZING)) {
            return;
        }
        OrderRecord order = payment.getOrderRecord();
        if (approve) {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReferenceNumber(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGatewayRouter.capture(payment.getMethod(), payment.getId());
            if (captureResult instanceof PaymentResult.Success) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                order.setOrderStatus(OrderStatus.PAID);
            } else {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(errorCode);
                payment.setErrorDescription(errorDescription);
            }
        } else {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
        }
        paymentRepository.save(payment);
        orderRepository.save(order);
        // OUTBOX PATTERN
        outboxEventPublisher.publish(
                EventAggregateType.PAYMENT,
                payment.getId(),
                "PAYMENT_STATUS_CHANGED",
                Map.of("orderId", payment.getOrderRecord().getId(),
                        "paymentId", payment.getId(),
                        "merchantId", payment.getOrderRecord().getMerchantId().toString(),
                        "orderStatus", payment.getOrderRecord().getOrderStatus().name(),
                        "paymentStatus",payment.getStatus().name(),
                        "amountUnits", payment.getOrderRecord().getAmount().getAmountUnits(),
                        "amountCurrency", payment.getOrderRecord().getAmount().getCurrency()
                )
        );
    }
}
