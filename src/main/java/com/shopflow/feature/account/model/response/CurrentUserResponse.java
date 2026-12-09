package com.shopflow.feature.account.model.response;

import java.util.List;

public record CurrentUserResponse(
        // Mã nghiệp vụ được dùng làm định danh tài khoản trong response.
        String id,
        // Tên đăng nhập của tài khoản hiện tại.
        String username,
        // Email của tài khoản hiện tại.
        String email,
        // Các role đang gắn với tài khoản.
        List<String> roles
) {
}
