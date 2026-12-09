package com.shopflow.feature.account.service;

import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.LoginRequest;
import com.shopflow.feature.account.model.request.RefreshRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.CurrentUserResponse;
import com.shopflow.feature.account.model.response.LoginResponse;
import com.shopflow.feature.account.model.response.RefreshResponse;
import com.shopflow.feature.account.model.response.RegisterResponse;

public interface AccountAuthService {
    // Đăng ký tài khoản mới sau khi kiểm tra thông tin định danh.
    RegisterResponse regist(RegisterRequest request);

    // Cập nhật trạng thái tài khoản theo quy tắc chuyển trạng thái.
    RegisterResponse updateAccount(AccountUpdateRequest request);

    // Xác thực thông tin đăng nhập và cấp cặp token cho tài khoản hợp lệ.
    LoginResponse login(LoginRequest request);

    // Kiểm tra refresh token và cấp cặp token mới cho phiên còn hiệu lực.
    RefreshResponse refresh(RefreshRequest request);

    // Thu hồi refresh token của phiên hiện tại.
    void logout(RefreshRequest request);

    // Trả profile và quyền của tài khoản đang được xác thực.
    CurrentUserResponse currentUser(String username);
}
