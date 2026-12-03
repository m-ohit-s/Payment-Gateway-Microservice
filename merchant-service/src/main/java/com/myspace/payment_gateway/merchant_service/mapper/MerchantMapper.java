package com.myspace.payment_gateway.merchant_service.mapper;

import com.myspace.payment_gateway.merchant_service.dto.response.MerchantResponse;
import com.myspace.payment_gateway.merchant_service.entity.Merchant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MerchantMapper {
    MerchantResponse toMerchantResponse(Merchant merchant);
}
