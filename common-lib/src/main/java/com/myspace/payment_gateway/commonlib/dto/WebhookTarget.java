package com.myspace.payment_gateway.commonlib.dto;

import java.util.UUID;

public record WebhookTarget(
        UUID configId,
        String targetUrl,
        String webhookSecret
) {
}
