package com.shopflow.feature.account.model.response;

public record LoginResponse(
        // Loại token dùng trong header Authorization (ví dụ "Bearer").
        String tokenType,
        // JWT gửi trong Authorization header để gọi các API được bảo vệ.
        String accessToken,
        // Thời hạn hiệu lực của access token tính theo giây.
        long expiresIn,
        // Refresh token gốc trả cho client; database chỉ lưu hash (SHA-256) của token này.
        String refreshToken,
        // Thời hạn hiệu lực của refresh token tính theo giây.
        long refreshTokenExpiresIn,
        // Mã nghiệp vụ của tài khoản vừa đăng nhập.
        String code,
        // Tên đăng nhập của tài khoản vừa đăng nhập.
        String username,
        // Email của tài khoản vừa đăng nhập.
        String email
) {

    // Che token để tránh lộ phiên đăng nhập nếu response vô tình bị ghi vào log.
    @Override
    public String toString() {
        return "LoginResponse["
                + "tokenType=" + tokenType
                + ", accessToken=***"
                + ", expiresIn=" + expiresIn
                + ", refreshToken=***"
                + ", refreshTokenExpiresIn=" + refreshTokenExpiresIn
                + ", code=" + code
                + ", username=" + username
                + ", email=" + email
                + "]";
    }
}
