package com.myspace.payment_gateway.apigateway.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myspace.payment_gateway.commonlib.exceptions.RateLimitException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class GatewayAuthFilter extends OncePerRequestFilter {
    private static final String BASIC_PREFIX = "Basic ";

    private final JwtAuthHandler jwtAuthHandler;
    private final ApiKeyAuthHandler apiKeyAuthHandler;
    private final RouteMatcher routeMatcher;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        log.info("Incoming request: {}", request.getRequestURI());

        if (routeMatcher.isPublic(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        Map<String, String> identityHeaders;
        try {
            if (authHeader != null && routeMatcher.isApiKeyRoute(request.getRequestURI()) && authHeader.startsWith(BASIC_PREFIX)) {
                identityHeaders = apiKeyAuthHandler.authenticate(authHeader, response);
            } else if (routeMatcher.isJwtRoute(request.getRequestURI())) {
                Cookie[] cookies = request.getCookies();
                if (cookies == null) {
                    reject(response, HttpStatus.UNAUTHORIZED, "INVALID_PERMISSION", "Permission Denied");
                    return;
                }
                String accessToken = Arrays.stream(cookies)
                        .filter(cookie -> cookie.getName().equals("access-token"))
                        .toList()
                        .getFirst()
                        .getValue();
                if (accessToken == null) {
                    reject(response, HttpStatus.UNAUTHORIZED, "INVALID_PERMISSION", "Permission Denied");
                    return;
                }
                identityHeaders = jwtAuthHandler.authenticate(accessToken);
            } else {
                reject(response, HttpStatus.UNAUTHORIZED, "INVALID_PERMISSION", "Permission Denied");
                return;
            }
            HeaderAugmentingRequestWrapper wrapped = new HeaderAugmentingRequestWrapper(request);
            identityHeaders.forEach(wrapped::putHeader);

            filterChain.doFilter(wrapped, response);
        } catch (RateLimitException rle) {
            response.setHeader("Retry-After", String.valueOf(rle.getRetryAfterSeconds()));
            reject(response, HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED", rle.getMessage());
        } catch (GatewayAuthenticationException ge) {
            reject(response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ge.getMessage());
        } catch (Exception e) {
            log.warn("Gateway auth failed for path: {}", request.getRequestURI(), e);
            reject(response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", e.getMessage());
        }
    }

    private void reject(HttpServletResponse response, HttpStatus status, String errorCode, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Map.of("errorCode", errorCode, "errorDescription", message));
    }
}
