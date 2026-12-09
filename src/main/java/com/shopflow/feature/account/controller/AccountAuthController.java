package com.shopflow.feature.account.controller;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.response.ApiResponseFactory;
import com.shopflow.feature.account.controller.api.AccountAuthApi;
import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.LoginRequest;
import com.shopflow.feature.account.model.request.RefreshRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.CurrentUserResponse;
import com.shopflow.feature.account.model.response.LoginResponse;
import com.shopflow.feature.account.model.response.RefreshResponse;
import com.shopflow.feature.account.model.response.RegisterResponse;
import com.shopflow.feature.account.service.AccountAuthService;
import com.shopflow.common.util.SecurityUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountAuthController implements AccountAuthApi {
    ApiResponseFactory apiResponseFactory;
    AccountAuthService service;

    // Bọc kết quả đăng ký tài khoản theo cấu trúc response chung của API.
    @Override
    public ApiResponse<RegisterResponse> register(RegisterRequest request) {
        return apiResponseFactory.success(service.regist(request));
    }

    // Bọc kết quả cập nhật trạng thái theo cấu trúc response chung của API.
    @Override
    public ApiResponse<RegisterResponse> updateAccount(AccountUpdateRequest request) {
        return apiResponseFactory.success(service.updateAccount(request));
    }

    // Bọc kết quả đăng nhập chứa cặp token theo cấu trúc response chung của API.
    @Override
    public ApiResponse<LoginResponse> loginer(LoginRequest request) {
        return apiResponseFactory.success(service.login(request));
    }

    // Bọc kết quả cấp lại token theo cấu trúc response chung của API.
    @Override
    public ApiResponse<RefreshResponse> refresh(RefreshRequest request) {
        return apiResponseFactory.success(service.refresh(request));
    }

    // Thu hồi phiên đăng nhập rồi trả response thành công không có dữ liệu.
    @Override
    public ApiResponse<Void> logout(RefreshRequest request) {
        service.logout(request);
        return apiResponseFactory.success();
    }

    // Lấy username từ security context để client không thể chọn tài khoản khác.
    @Override
    public ApiResponse<CurrentUserResponse> currentUser() {
        return apiResponseFactory.success(service.currentUser(SecurityUtil.getCurrentUsername()));
    }

}
