package com.shopflow.feature.account.mapper;

import com.shopflow.feature.account.entity.AuthUserAccount;
import com.shopflow.feature.account.model.response.CurrentUserResponse;
import com.shopflow.feature.account.model.response.LoginResponse;
import com.shopflow.feature.account.model.response.RefreshResponse;
import com.shopflow.feature.account.model.response.RegisterResponse;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor"
)
@Component
public class AccountAuthMapperImpl implements AccountAuthMapper {

    @Override
    public RegisterResponse toRegisterResponse(AuthUserAccount account) {
        if ( account == null ) {
            return null;
        }

        String code = null;
        String username = null;
        String email = null;
        String status = null;

        code = account.getCode();
        username = account.getUsername();
        email = account.getEmail();
        if ( account.getAccountStatus() != null ) {
            status = account.getAccountStatus().name();
        }

        RegisterResponse registerResponse = new RegisterResponse( code, username, email, status );

        return registerResponse;
    }

    @Override
    public CurrentUserResponse toCurrentUserResponse(AuthUserAccount account, List<String> roles) {
        if ( account == null && roles == null ) {
            return null;
        }

        String id = null;
        String username = null;
        String email = null;
        if ( account != null ) {
            id = account.getCode();
            username = account.getUsername();
            email = account.getEmail();
        }
        List<String> roles1 = null;
        List<String> list = roles;
        if ( list != null ) {
            roles1 = new ArrayList<String>( list );
        }

        CurrentUserResponse currentUserResponse = new CurrentUserResponse( id, username, email, roles1 );

        return currentUserResponse;
    }

    @Override
    public LoginResponse toLoginResponse(AuthUserAccount account, String tokenType, String accessToken, long accessTokenTtlSeconds, String refreshToken, long refreshTokenTtlSeconds) {
        if ( account == null && tokenType == null && accessToken == null && refreshToken == null ) {
            return null;
        }

        String code = null;
        String username = null;
        String email = null;
        if ( account != null ) {
            code = account.getCode();
            username = account.getUsername();
            email = account.getEmail();
        }
        String tokenType1 = null;
        tokenType1 = tokenType;
        String accessToken1 = null;
        accessToken1 = accessToken;
        long expiresIn = 0L;
        expiresIn = accessTokenTtlSeconds;
        String refreshToken1 = null;
        refreshToken1 = refreshToken;
        long refreshTokenExpiresIn = 0L;
        refreshTokenExpiresIn = refreshTokenTtlSeconds;

        LoginResponse loginResponse = new LoginResponse( tokenType1, accessToken1, expiresIn, refreshToken1, refreshTokenExpiresIn, code, username, email );

        return loginResponse;
    }

    @Override
    public RefreshResponse toRefreshResponse(String tokenType, String accessToken, long accessTokenTtlSeconds, String refreshToken, long refreshTokenTtlSeconds) {
        if ( tokenType == null && accessToken == null && refreshToken == null ) {
            return null;
        }

        String tokenType1 = null;
        tokenType1 = tokenType;
        String accessToken1 = null;
        accessToken1 = accessToken;
        long expiresIn = 0L;
        expiresIn = accessTokenTtlSeconds;
        String refreshToken1 = null;
        refreshToken1 = refreshToken;
        long refreshTokenExpiresIn = 0L;
        refreshTokenExpiresIn = refreshTokenTtlSeconds;

        RefreshResponse refreshResponse = new RefreshResponse( tokenType1, accessToken1, expiresIn, refreshToken1, refreshTokenExpiresIn );

        return refreshResponse;
    }
}
