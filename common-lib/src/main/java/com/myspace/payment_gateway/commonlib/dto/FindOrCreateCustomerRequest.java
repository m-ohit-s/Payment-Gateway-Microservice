package com.myspace.payment_gateway.commonlib.dto;

import java.util.UUID;

public record FindOrCreateCustomerRequest(
       UUID merchantId,
       String name,
       String email,
       String phone
) {
}
