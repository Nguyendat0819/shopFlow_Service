package com.shopflow.feature.account.model.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        // Refresh token của phiên cần gia hạn hoặc đăng xuất.
        @NotBlank(message = "Refresh token không được để trống")
        String refreshToken
) {
    // Che refresh token để không lộ thông tin có thể dùng lại nếu request bị ghi vào log.
    @Override
    public String toString() {
        return "RefreshRequest[refreshToken=***]";
    }
}
