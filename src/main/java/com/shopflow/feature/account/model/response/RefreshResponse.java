package com.shopflow.feature.account.model.response;

public record RefreshResponse(
        // Client dùng token type này khi gửi access token trong Authorization header.
        String tokenType,
        // JWT mới để client tiếp tục gọi các API được bảo vệ.
        String accessToken,
        // Thời hạn access token tính bằng giây.
        long expiresIn,
        // Refresh token gốc trả cho client; database chỉ lưu hash (SHA-256) của token này.
        String refreshToken,
        // Thời hạn refresh token tính bằng giây.
        long refreshTokenExpiresIn
) {
    // Che token để tránh lộ phiên đăng nhập nếu response bị ghi vào log.
    @Override
    public String toString() {
        return "RefreshResponse[tokenType=" + tokenType
                + ", accessToken=***"
                + ", expiresIn=" + expiresIn
                + ", refreshToken=***"
                + ", refreshTokenExpiresIn=" + refreshTokenExpiresIn
                + "]";
    }
}
