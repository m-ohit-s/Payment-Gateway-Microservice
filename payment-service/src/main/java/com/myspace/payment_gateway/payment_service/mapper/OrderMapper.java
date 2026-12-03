package com.myspace.payment_gateway.payment_service.mapper;

import com.myspace.payment_gateway.payment_service.dto.response.OrderResponse;
import com.myspace.payment_gateway.payment_service.entity.OrderRecord;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse toOrderResponse(OrderRecord orderRecord);
}
