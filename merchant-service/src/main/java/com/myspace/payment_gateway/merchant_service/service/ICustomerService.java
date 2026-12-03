package com.myspace.payment_gateway.merchant_service.service;

import java.util.UUID;

public interface ICustomerService {

    UUID findOrCreate(UUID merchantId, String email, String name, String phone);
}
