package com.shopflow.feature.account.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleCreateRequest(

        // Mã vai trò duy nhất; không được đổi sau khi tạo vì các bảng liên kết tham chiếu mã này.
        @NotBlank(message = "Mã vai trò không được để trống")
        @Size(max = 50, message = "Mã vai trò không được vượt quá 50 ký tự")
        String code,

        // Tên hiển thị của vai trò.
        @NotBlank(message = "Tên vai trò không được để trống")
        @Size(max = 100, message = "Tên vai trò không được vượt quá 100 ký tự")
        String roleName,

        // Mô tả tùy chọn về phạm vi nghiệp vụ của vai trò.
        @Size(max = 500, message = "Mô tả vai trò không được vượt quá 500 ký tự")
        String description
) {
}
