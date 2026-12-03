package com.myspace.payment_gateway.payment_service.mapper;

import com.myspace.payment_gateway.payment_service.dto.response.PaymentResponse;
import com.myspace.payment_gateway.payment_service.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {
    List<PaymentResponse> toPaymentResponse(List<Payment> payment);

    @Mapping(source = "method", target = "paymentMethod")
    @Mapping(source = "status", target = "paymentStatus")
    PaymentResponse toPaymentResponse(Payment payment);
}
