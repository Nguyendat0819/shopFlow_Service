package com.shopflow.feature.account.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        // Tên đăng nhập của tài khoản; không gắn regex chặt để tránh lộ quy tắc khi đăng nhập.
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Size(max = 100, message = "Tên đăng nhập không được vượt quá 100 ký tự")
        String username,

        // Mật khẩu dạng thô; giữ tên field "password" để Jackson giữ RAW và LogExecutionAspect tự che.
        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(max = 100, message = "Mật khẩu không được vượt quá 100 ký tự")
        String password
) {

    // Che mật khẩu để tránh lộ dữ liệu nhạy cảm nếu request vô tình bị ghi vào log.
    @Override
    public String toString() {
        return "LoginRequest[username=" + username + ", password=***]";
    }
}
