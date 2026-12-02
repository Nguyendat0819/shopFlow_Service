package com.shopflow.feature.account.model.response;

public record RegisterResponse(
        String code,
        String username,
        String email,
        String status
) {
}
