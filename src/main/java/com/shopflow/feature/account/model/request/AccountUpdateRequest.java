package com.shopflow.feature.account.model.request;

import com.shopflow.feature.account.constant.AccountStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccountUpdateRequest(

        // Mã nghiệp vụ của tài khoản cần cập nhật trạng thái.
        @NotBlank(message = "Mã tài khoản không được để trống")
        @Size(max = 50, message = "Mã tài khoản không được vượt quá 50 ký tự")
        String code,

        // Trạng thái mới của tài khoản theo danh sách AccountStatus.
        @NotNull(message = "Trạng thái tài khoản không được để trống")
        AccountStatus accountStatus
) {
}
