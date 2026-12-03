package com.myspace.payment_gateway.payment_service.controller;

import com.myspace.payment_gateway.commonlib.context.MerchantContext;
import com.myspace.payment_gateway.payment_service.dto.request.PaymentInitRequest;
import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;
import com.myspace.payment_gateway.payment_service.service.IPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final IPaymentService paymentService;
    private final MerchantContext merchantContext;


    @PostMapping
    public ResponseEntity<PaymentResponse> initiate(
            @RequestBody PaymentInitRequest paymentInitRequest,
            @RequestHeader(value = "X-Idempotency-Key", required = false)  String idempotencyKey
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        paymentService.initiate(merchantContext.getMerchantId(), paymentInitRequest, idempotencyKey)
                );
    }

    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capture(@PathVariable UUID paymentId) {
        return ResponseEntity.ok(
                paymentService.capture(merchantContext.getMerchantId(), paymentId)
        );
    }

}
