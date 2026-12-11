package com.shopflow.feature.account.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleUpdateRequest(
        // Tên hiển thị của vai trò.
        @NotBlank(message = "Tên vai trò không được để trống")
        @Size(max = 100, message = "Tên vai trò không được vượt quá 100 ký tự")
        String roleName,

        // Mô tả tùy chọn về phạm vi nghiệp vụ của vai trò.
        @Size(max = 500, message = "Mô tả vai trò không được vượt quá 500 ký tự")
        String description
) {
}
