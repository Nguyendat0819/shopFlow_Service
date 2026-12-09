package com.shopflow.feature.account.model.response;

public record RegisterResponse(
        // Mã nghiệp vụ của tài khoản.
        String code,
        // Tên đăng nhập của tài khoản.
        String username,
        // Email đã đăng ký.
        String email,
        // Trạng thái hiện tại của tài khoản.
        String status
) {
}
