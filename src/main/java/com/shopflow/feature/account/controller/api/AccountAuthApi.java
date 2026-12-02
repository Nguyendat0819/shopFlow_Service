package com.shopflow.feature.account.controller.api;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.security.RequiresPermission;
import com.shopflow.feature.account.constant.PermissionDefine;
import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.RegisterResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


import static com.shopflow.feature.account.constant.PermissionDefine.ADMIN_ACCOUNT_STATUS_UPDATE;
@RequestMapping("/api/auth")
public interface AccountAuthApi {
    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản")
    ApiResponse<RegisterResponse> register(@Valid @RequestBody RegisterRequest request);


    @PutMapping("/updateAccount")
    @Operation(summary = "Cập nhật trạng thái tài khoản")
    @RequiresPermission(ADMIN_ACCOUNT_STATUS_UPDATE)
    ApiResponse<RegisterResponse> updateAccount(@Valid @RequestBody AccountUpdateRequest request);
}
