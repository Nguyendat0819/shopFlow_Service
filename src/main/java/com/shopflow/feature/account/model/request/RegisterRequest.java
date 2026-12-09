package com.shopflow.feature.account.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        // Tên đăng nhập dùng để định danh tài khoản và đăng nhập hệ thống.
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Size(max = 100, message = "Tên đăng nhập không được vượt quá 100 ký tự")
        @Pattern(
                regexp = "^[a-z][a-z0-9._-]{3,31}$",
                message = "Username phải bắt đầu bằng chữ thường và chỉ chứa chữ thường, số, dấu chấm, gạch dưới hoặc gạch ngang."
        )
        String username,

        // Mật khẩu thô của tài khoản; service mã hóa trước khi lưu.
        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 8, max = 100, message = "Mật khẩu phải từ 8 đến 100 ký tự")
        String password,

        // Email liên hệ và định danh phụ của tài khoản.
        @NotBlank(message = "Email không được để trống")
        @Email(
                message = "Định dạng email không hợp lệ",
                regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )
        @Size(max = 254, message = "Email không được vượt quá 254 ký tự")
        String email
){}
