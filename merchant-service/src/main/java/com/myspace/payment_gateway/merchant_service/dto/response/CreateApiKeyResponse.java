package com.myspace.payment_gateway.merchant_service.dto.response;

import com.myspace.payment_gateway.commonlib.enums.Environment;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateApiKeyResponse {
    private UUID id;
    private String keyId;
    private String keySecret;
    private Environment environment;
}
