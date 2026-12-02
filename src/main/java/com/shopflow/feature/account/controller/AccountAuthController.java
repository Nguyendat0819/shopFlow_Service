package com.shopflow.feature.account.controller;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.response.ApiResponseFactory;
import com.shopflow.feature.account.controller.api.AccountAuthApi;
import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.RegisterResponse;
import com.shopflow.feature.account.service.AccountAuthService;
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
    @Override
    public ApiResponse<RegisterResponse> register(RegisterRequest request) {
        return apiResponseFactory.success(service.regist(request));
    }

    @Override
    public ApiResponse<RegisterResponse> updateAccount(AccountUpdateRequest request) {
        return apiResponseFactory.success(service.updateAccount(request));
    }

}
