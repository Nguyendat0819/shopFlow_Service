package com.shopflow.feature.account.service;

import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.RegisterResponse;

public interface AccountAuthService {
    RegisterResponse regist(RegisterRequest request);
    RegisterResponse updateAccount(AccountUpdateRequest request);
}
