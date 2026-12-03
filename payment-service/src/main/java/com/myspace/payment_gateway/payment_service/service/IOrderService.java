package com.myspace.payment_gateway.payment_service.service;


import com.myspace.payment_gateway.payment_service.dto.request.CreateOrderRequest;
import com.myspace.payment_gateway.payment_service.dto.response.OrderResponse;
import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;

import java.util.List;
import java.util.UUID;

public interface IOrderService {

    OrderResponse create(UUID merchantId, CreateOrderRequest orderRequest);

    OrderResponse getById(UUID merchantId, UUID orderId);

    OrderResponse cancel(UUID merchantId, UUID orderId);

    List<PaymentResponse> getByMerchantId(UUID merchantId, UUID orderId);
}
