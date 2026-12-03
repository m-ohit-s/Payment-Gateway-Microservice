package com.myspace.payment_gateway.merchant_service.service;



import com.myspace.payment_gateway.merchant_service.dto.request.MerchantActivateRequest;
import com.myspace.payment_gateway.merchant_service.dto.response.MerchantActivateResponse;

import java.util.UUID;

public interface IMerchantService {
    MerchantActivateResponse activateMerchant(UUID merchantId, MerchantActivateRequest merchantActivateRequest);
}
