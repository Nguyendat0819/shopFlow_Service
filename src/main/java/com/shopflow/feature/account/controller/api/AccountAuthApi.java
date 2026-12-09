package com.shopflow.feature.account.controller.api;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.security.RequiresPermission;
import com.shopflow.feature.account.constant.AccountConst;
import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.LoginRequest;
import com.shopflow.feature.account.model.request.RefreshRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.CurrentUserResponse;
import com.shopflow.feature.account.model.response.LoginResponse;
import com.shopflow.feature.account.model.response.RefreshResponse;
import com.shopflow.feature.account.model.response.RegisterResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import static com.shopflow.feature.account.constant.PermissionDefine.ADMIN_ACCOUNT_STATUS_UPDATE;
@RequestMapping(AccountConst.AUTH_API_BASE_PATH)
public interface AccountAuthApi {
    // Nhận thông tin đăng ký và trả dữ liệu tài khoản mới.
    @PostMapping(AccountConst.AUTH_REGISTER_PATH)
    @Operation(summary = "Đăng ký tài khoản")
    ApiResponse<RegisterResponse> register(@Valid @RequestBody RegisterRequest request);


    // Nhận yêu cầu cập nhật trạng thái tài khoản của quản trị viên.
    @PutMapping(AccountConst.AUTH_UPDATE_ACCOUNT_PATH)
    @Operation(summary = "Cập nhật trạng thái tài khoản")
    @RequiresPermission(ADMIN_ACCOUNT_STATUS_UPDATE)
    ApiResponse<RegisterResponse> updateAccount(@Valid @RequestBody AccountUpdateRequest request);

    // Xác thực thông tin đăng nhập và trả access token cùng refresh token.
    @PostMapping(AccountConst.AUTH_LOGIN_PATH)
    @Operation(summary = "Đăng nhập tài khoản")
    ApiResponse<LoginResponse> loginer(@Valid @RequestBody LoginRequest request);

    // Nhận refresh token để cấp lại cặp token khi phiên còn hiệu lực.
    @PostMapping(AccountConst.AUTH_REFRESH_PATH)
    @Operation(summary = "Cấp lại access token")
    ApiResponse<RefreshResponse> refresh(@Valid @RequestBody RefreshRequest request);

    // Thu hồi refresh token của phiên đang đăng xuất.
    @PostMapping(AccountConst.AUTH_LOGOUT_PATH)
    @Operation(summary = "Đăng xuất phiên hiện tại")
    ApiResponse<Void> logout(@Valid @RequestBody RefreshRequest request);

    // Trả thông tin tài khoản hiện tại từ security context.
    @GetMapping(AccountConst.AUTH_CURRENT_USER_PATH)
    @Operation(summary = "Lấy thông tin tài khoản hiện tại")
    ApiResponse<CurrentUserResponse> currentUser();
}
