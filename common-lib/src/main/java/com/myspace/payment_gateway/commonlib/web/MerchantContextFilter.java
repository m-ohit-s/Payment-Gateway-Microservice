package com.myspace.payment_gateway.commonlib.web;

import com.myspace.payment_gateway.commonlib.context.MerchantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@RequiredArgsConstructor
public class MerchantContextFilter extends OncePerRequestFilter {
    private final String MERCHANT_ID_HEADER = "X-Merchant-Id";
    private final String KEY_ID_HEADER = "X-Key-Id";

    private final MerchantContext merchantContext;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String merchantId = request.getHeader(MERCHANT_ID_HEADER);
        if (merchantId != null && !merchantId.isBlank()) {
            merchantContext.setMerchantId(UUID.fromString(merchantId));
        }

        String keyId = request.getHeader(KEY_ID_HEADER);
        if (keyId != null && !keyId.isBlank()) {
            merchantContext.setKeyId(keyId);
        }
        filterChain.doFilter(request, response);
    }
}
