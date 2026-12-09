package com.shopflow.feature.account.mapper;

import com.shopflow.feature.account.entity.AuthUserAccount;
import com.shopflow.feature.account.model.response.CurrentUserResponse;
import com.shopflow.feature.account.model.response.LoginResponse;
import com.shopflow.feature.account.model.response.RefreshResponse;
import com.shopflow.feature.account.model.response.RegisterResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountAuthMapper {

    // Response đăng ký dùng trường `status` dạng chuỗi thay cho enum trạng thái nội bộ.
    @Mapping(target = "code", source = "account.code")
    @Mapping(target = "username", source = "account.username")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "status", source = "account.accountStatus")
    RegisterResponse toRegisterResponse(AuthUserAccount account);

    // Profile API dùng mã tài khoản làm `id`; danh sách role được truyền từ truy vấn repository.
    @Mapping(target = "id", source = "account.code")
    @Mapping(target = "username", source = "account.username")
    @Mapping(target = "email", source = "account.email")
    @Mapping(target = "roles", source = "roles")
    CurrentUserResponse toCurrentUserResponse(AuthUserAccount account, List<String> roles);

    // Chuyển tài khoản và cặp token thành response đăng nhập.
    @Mapping(target = "tokenType", source = "tokenType")
    @Mapping(target = "accessToken", source = "accessToken")
    @Mapping(target = "expiresIn", source = "accessTokenTtlSeconds")
    @Mapping(target = "refreshToken", source = "refreshToken")
    @Mapping(target = "refreshTokenExpiresIn", source = "refreshTokenTtlSeconds")
    @Mapping(target = "code", source = "account.code")
    @Mapping(target = "username", source = "account.username")
    @Mapping(target = "email", source = "account.email")
    LoginResponse toLoginResponse(
            AuthUserAccount account,
            String tokenType,
            String accessToken,
            long accessTokenTtlSeconds,
            String refreshToken,
            long refreshTokenTtlSeconds);

    // Chuyển cặp token mới thành response của API refresh.
    @Mapping(target = "tokenType", source = "tokenType")
    @Mapping(target = "accessToken", source = "accessToken")
    @Mapping(target = "expiresIn", source = "accessTokenTtlSeconds")
    @Mapping(target = "refreshToken", source = "refreshToken")
    @Mapping(target = "refreshTokenExpiresIn", source = "refreshTokenTtlSeconds")
    RefreshResponse toRefreshResponse(
            String tokenType,
            String accessToken,
            long accessTokenTtlSeconds,
            String refreshToken,
            long refreshTokenTtlSeconds);
}
