package com.myspace.payment_gateway.merchant_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;

public record LoginRequest (
        @NonNull
        @Email
        String email,

        @NotBlank
//        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!]){8,}$", message = "password is not in correct format")
        String password
) {
}
