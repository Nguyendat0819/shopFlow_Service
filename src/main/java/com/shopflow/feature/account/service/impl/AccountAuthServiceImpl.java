package com.shopflow.feature.account.service.impl;

import com.shopflow.common.config.JwtProperties;
import com.shopflow.common.exception.BusinessException;
import com.shopflow.common.response.DomainCode;
import com.shopflow.feature.account.constant.AccountConst;
import com.shopflow.feature.account.constant.AccountErrorCode;
import com.shopflow.feature.account.constant.AccountStatus;
import com.shopflow.feature.account.entity.AuthRefreshToken;
import com.shopflow.feature.account.entity.AuthUserAccount;
import com.shopflow.feature.account.mapper.AccountAuthMapper;
import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.LoginRequest;
import com.shopflow.feature.account.model.request.RefreshRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.CurrentUserResponse;
import com.shopflow.feature.account.model.response.LoginResponse;
import com.shopflow.feature.account.model.response.RefreshResponse;
import com.shopflow.feature.account.model.response.RegisterResponse;
import com.shopflow.feature.account.repository.custom.AuthRefreshTokenRepository;
import com.shopflow.feature.account.repository.custom.AuthUserAccountRepository;
import com.shopflow.feature.account.repository.custom.support.AccountCodeSequenceRepository;
import com.shopflow.feature.account.service.AccountAuthService;
import com.shopflow.feature.account.service.AccountSuport;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Locale;

import static com.shopflow.common.util.Const.PREFERRED_USERNAME;
import static com.shopflow.common.util.Const.ROLES;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountAuthServiceImpl implements AccountAuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    AuthUserAccountRepository authUserRepository;
    AccountCodeSequenceRepository accountCodeSequenceRepository;
    PasswordEncoder passwordEncoder;
    AuthRefreshTokenRepository refreshTokenRepository;
    AccountAuthMapper accountAuthMapper;
    JwtEncoder jwtEncoder;
    JwtProperties jwtProperties;

    // Tạo tài khoản sau khi chuẩn hóa và kiểm tra thông tin định danh.
    @Override
    public RegisterResponse regist(RegisterRequest request) {
        // Bước 1: Chuẩn hóa username/email để biến thể hoa-thường hoặc khoảng trắng được xem là cùng tài khoản.
        RegisterRequest validateRequest = validateRegist(request);

        // Bước 2: Từ chối đăng ký nếu username hoặc email đã thuộc tài khoản khác.
        boolean existedUserName = authUserRepository.existsByUsernameAndIsDeleted(validateRequest.username(),AccountConst.NOT_DELETED);
        boolean existedEmail = authUserRepository.existsByEmailAndIsDeleted(validateRequest.email(),AccountConst.NOT_DELETED);
        if(existedUserName || existedEmail) {
            throw new BusinessException(AccountErrorCode.DUPLICATE_DATA);
        }

        // Bước 3: Tạo và lưu tài khoản mới với mật khẩu đã mã hóa.
        AuthUserAccount account = new AuthUserAccount();
        account.setCode(AccoutCodeGenerate());
        account.setUsername(validateRequest.username());
        account.setPasswordHash(passwordEncoder.encode(validateRequest.password()));
        account.setEmail(validateRequest.email());
        account.setCreatedBy(AccountConst.SYSTEM_ACTOR);

        AuthUserAccount savedAccount;
        try{
            savedAccount = authUserRepository.save(account);
        }catch(DataIntegrityViolationException e){
            // Unique constraint xử lý race condition nếu hai request cùng vượt qua bước kiểm tra exists.
            throw new BusinessException(AccountErrorCode.DUPLICATE_DATA);
        }
        log.info("Tạo tài khoản thành công: {}", savedAccount.getCode());

        // Bước 4: Chuyển tài khoản đã lưu sang response công khai.
        return accountAuthMapper.toRegisterResponse(savedAccount);
    }

    // Cập nhật trạng thái tài khoản theo ma trận chuyển trạng thái được phép.
    @Override
    public RegisterResponse updateAccount(AccountUpdateRequest request) {
        // Bước 1: Kiểm tra request có trạng thái cần cập nhật.
        if (request == null || request.accountStatus() == null){
            log.warn("Từ chối cập nhật trạng thái tài khoản: request hoặc accountStatus bị thiếu");
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }

        // Bước 2: Tìm tài khoản hiện có để không tạo mới khi mã không tồn tại.
        AuthUserAccount account = authUserRepository.findByCodeAndIsDeleted(request.code(),AccountConst.NOT_DELETED)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy tài khoản khi cập nhật trạng thái: code={}", request.code());
                    return new BusinessException(AccountErrorCode.ACCOUNT_NOT_FOUND);
                });

        // Bước 3: Đọc trạng thái hiện tại và xác định trạng thái đích.
        AccountStatus accountStatusNow = account.getAccountStatus();
        AccountStatus requestedStatus = request.accountStatus();

        // Bước 4: Chỉ chấp nhận chuyển trạng thái thuộc ma trận nghiệp vụ để tránh ghi trạng thái tùy ý.
        boolean transitionAllowed = switch (accountStatusNow) {
            case PENDING -> requestedStatus == AccountStatus.ACTIVE || requestedStatus == AccountStatus.DISABLED;
            case ACTIVE -> requestedStatus == AccountStatus.LOCKED || requestedStatus == AccountStatus.DISABLED;
            case LOCKED -> requestedStatus == AccountStatus.ACTIVE || requestedStatus == AccountStatus.DISABLED;
            case DISABLED -> requestedStatus == AccountStatus.ACTIVE;
        };

        if (!transitionAllowed) {
            log.warn("Từ chối chuyển trạng thái tài khoản: code={}, from={}, to={}",
                    account.getCode(), accountStatusNow, requestedStatus);
            throw new BusinessException(AccountErrorCode.INVALID_STATUS_TRANSITION);
        }

        // Bước 5: Cập nhật trạng thái và làm sạch dữ liệu khóa khi cần.
        account.setAccountStatus(requestedStatus);
        // Khi kích hoạt, xóa dữ liệu khóa cũ; khóa/vô hiệu hóa do admin đặt không tự hết hạn.
        if (requestedStatus == AccountStatus.ACTIVE) {
            account.setFailedLoginCount(AccountConst.FAILED_LOGIN_COUNT_RESET_VALUE);
            account.setLockedUntil(null);
        } else if (requestedStatus == AccountStatus.LOCKED || requestedStatus == AccountStatus.DISABLED) {
            // LOCKED từ thao tác quản trị là khóa vô thời hạn.
            account.setLockedUntil(null);
        }

        // Bước 6: Lưu thay đổi và ánh xạ kết quả trả về.
        AuthUserAccount savedAccount = authUserRepository.save(account);
        log.info("Đã cập nhật trạng thái tài khoản: code={}, from={}, to={}",
                savedAccount.getCode(), accountStatusNow, savedAccount.getAccountStatus());
        return accountAuthMapper.toRegisterResponse(savedAccount);
    }

    // Xác thực thông tin đăng nhập, cập nhật trạng thái tài khoản và cấp cặp token khi hợp lệ.
    // BusinessException không rollback để giữ số lần sai và thao tác tự mở khóa.
    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public LoginResponse login(LoginRequest request) {
        // Bước 1: Kiểm tra request và chuẩn hóa username, giữ nguyên mật khẩu gốc.
        AccountSuport.requireNonNull(request);
        String username = AccountSuport.requireLowercase(request.username());
        String rawPassword = AccountSuport.requirePassword(request.password());

        // Bước 2: Tìm tài khoản và tự mở khóa nếu thời gian khóa tạm đã kết thúc.
        AuthUserAccount accountLogin = authUserRepository.findByUsernameAndIsDeleted(username,AccountConst.NOT_DELETED)
                .orElseThrow(() -> {
            log.warn("Đăng nhập thất bại: tài khoản không tồn tại");
            return new BusinessException(DomainCode.NOT_FOUND,AccountErrorCode.INVALID_CREDENTIALS);
        });

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
        if(accountLogin.getAccountStatus() == AccountStatus.DISABLED && accountLogin.getLockedUntil() != null){
            if(accountLogin.getLockedUntil().isAfter(nowUtc)){
                log.warn("Từ chối đăng nhập do tài khoản đang trong thời gian khóa tạm: code={}", accountLogin.getCode());
                // TODO: ghi auth_login_history với LoginFailureReason.ACCOUNT_LOCKED (không tăng failedLoginCount)
                throw new BusinessException(AccountErrorCode.ACCOUNT_UNAVAILABLE);
            }
            // Đã hết hạn khóa tạm -> tự động mở khóa và reset bộ đếm trước khi xác minh mật khẩu (BR-LCK-04)
            accountLogin.setAccountStatus(AccountStatus.ACTIVE);
            accountLogin.setFailedLoginCount(AccountConst.FAILED_LOGIN_COUNT_RESET_VALUE);
            accountLogin.setLockedUntil(null);
            accountLogin = authUserRepository.save(accountLogin);
            log.info("Tự động mở khóa tài khoản do hết hạn khóa tạm: code={}", accountLogin.getCode());
        }

        // Bước 3: Xác minh mật khẩu; lưu số lần thất bại trước khi trả lỗi.
        if (!passwordEncoder.matches(rawPassword, accountLogin.getPasswordHash())) {
            accountLogin.setFailedLoginCount(accountLogin.getFailedLoginCount() + 1);
            authUserRepository.save(accountLogin);
            log.warn("Đăng nhập thất bại do mật khẩu không đúng: code={}, failedLoginCount={}",
                    accountLogin.getCode(), accountLogin.getFailedLoginCount());
            throw new BusinessException(AccountErrorCode.INVALID_CREDENTIALS);
        }

        // Bước 4: Chỉ kiểm tra trạng thái sau mật khẩu hợp lệ để không làm lộ trạng thái tài khoản.
        AccountStatus accountStatus = accountLogin.getAccountStatus();
        if (accountStatus == null) {
            log.error("Trạng thái tài khoản bị null trong DB: code={}", accountLogin.getCode());
            throw new BusinessException(AccountErrorCode.ACCOUNT_UNAVAILABLE);
        }
        switch (accountStatus) {
            case ACTIVE -> {

            }
            case PENDING -> {
                log.warn("Từ chối đăng nhập do tài khoản chưa kích hoạt: code={}", accountLogin.getCode());
                // TODO: ghi auth_login_history với LoginFailureReason.ACCOUNT_PENDING
                throw new BusinessException(AccountErrorCode.ACCOUNT_PENDING);
            }
            case LOCKED -> {
                log.warn("Từ chối đăng nhập do tài khoản đang bị khóa: code={}", accountLogin.getCode());
                // TODO: ghi auth_login_history với LoginFailureReason.ACCOUNT_LOCKED
                throw new BusinessException(AccountErrorCode.ACCOUNT_UNAVAILABLE);
            }
            case DISABLED -> {
                log.warn("Từ chối đăng nhập do tài khoản đã bị vô hiệu hóa: code={}", accountLogin.getCode());
                // TODO: ghi auth_login_history với LoginFailureReason.ACCOUNT_DISABLED
                throw new BusinessException(AccountErrorCode.ACCOUNT_UNAVAILABLE);
            }
        }


        // Bước 5: Ghi nhận lần đăng nhập thành công và tạo response chứa cặp token.
        accountLogin.setFailedLoginCount(AccountConst.FAILED_LOGIN_COUNT_RESET_VALUE);
        accountLogin.setLastLoginAt(nowUtc);
        authUserRepository.save(accountLogin);
        LoginResponse response = createLoginResponse(accountLogin);
        log.info("Đăng nhập thành công: code={}", accountLogin.getCode());
        return response;
    }

    // Xác thực refresh token, kiểm tra tài khoản và xoay vòng token trong cùng transaction.
    // Transaction kết hợp khóa dòng trong repository ngăn hai request dùng cùng refresh token đồng thời.
    @Override
    @Transactional
    public RefreshResponse refresh(RefreshRequest request) {
        // Bước 1: Kiểm tra request và băm refresh token để tra cứu an toàn.
        AccountSuport.requireNonNull(request);
        String tokenHash = hashRefreshToken(AccountSuport.requireText(request.refreshToken()));
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // Bước 2: Xác nhận token còn hạn, chưa bị thu hồi và khóa dòng trong lúc xử lý.
        AuthRefreshToken storedToken = refreshTokenRepository
                .findByTokenHashAndIsDeletedForUpdate(tokenHash, AccountConst.NOT_DELETED)
                .filter(token -> token.getRevokedAt() == null && token.getExpiresAt().isAfter(now))
                .orElseThrow(() -> {
                    log.warn("Từ chối refresh token không hợp lệ, đã thu hồi hoặc hết hạn");
                    return new BusinessException(AccountErrorCode.INVALID_SESSION);
                });

        // Bước 3: Chỉ gia hạn phiên nếu tài khoản tương ứng vẫn đang ACTIVE.
        AuthUserAccount account = authUserRepository
                .findByCodeAndIsDeleted(storedToken.getUserCode(), AccountConst.NOT_DELETED)
                .filter(user -> user.getAccountStatus() == AccountStatus.ACTIVE)
                .orElseThrow(() -> {
                    log.warn("Từ chối refresh cho tài khoản không hoạt động: code={}", storedToken.getUserCode());
                    return new BusinessException(AccountErrorCode.INVALID_SESSION);
                });

        // Bước 4: Giữ một bản ghi cho mỗi phiên; refresh chỉ thay hash token hiện hành.
        RefreshResponse response = createRefreshResponse(account, storedToken);
        log.info("Đã xoay vòng refresh token: code={}", account.getCode());
        log.info("Thông tin phản hồi làm mới token: {}", response.toString());
        return response;
    }

    // Thu hồi refresh token của phiên hiện tại nếu token còn hiệu lực.
    // Access JWT hiện có vẫn dùng được đến thời điểm exp vì thao tác này chỉ ngăn cấp token mới.
    @Override
    @Transactional
    public void logout(RefreshRequest request) {
        // Bước 1: Kiểm tra request và băm refresh token để tìm phiên cần đăng xuất.
        AccountSuport.requireNonNull(request);
        String tokenHash = hashRefreshToken(AccountSuport.requireText(request.refreshToken()));

        // Bước 2: Thu hồi token nếu phiên tồn tại và chưa bị thu hồi.
        refreshTokenRepository.findByTokenHashAndIsDeletedForUpdate(tokenHash, AccountConst.NOT_DELETED)
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> {
                    token.setRevokedAt(LocalDateTime.now(ZoneOffset.UTC));
                    refreshTokenRepository.save(token);
                    log.info("Đã đăng xuất phiên: code={}", token.getUserCode());
                });
    }

    // Trả profile của tài khoản đang hoạt động gắn với username đã xác thực.
    @Override
    public CurrentUserResponse currentUser(String username) {
        // Bước 1: Đọc lại trạng thái ACTIVE để JWT còn hạn không mở profile sau khi tài khoản bị khóa.
        AuthUserAccount account = authUserRepository
                .findByUsernameAndIsDeleted(AccountSuport.requireLowercase(username), AccountConst.NOT_DELETED)
                .filter(user -> user.getAccountStatus() == AccountStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(AccountErrorCode.INVALID_SESSION));

        // Bước 2: Ánh xạ profile cùng danh sách quyền hiện tại của tài khoản.
        return accountAuthMapper.toCurrentUserResponse(
                account,
                authUserRepository.findRoleCodesByUserCode(account.getCode()));
    }

    // Tạo response đăng nhập từ tài khoản, cặp token và thời hạn tương ứng.
    private LoginResponse createLoginResponse(AuthUserAccount account) {
        // Bước 1: Cấp access token và refresh token mới cho tài khoản.
        TokenPair tokens = createLoginTokenPair(account);

        // Bước 2: Ánh xạ thông tin tài khoản và thời hạn token sang response.
        return accountAuthMapper.toLoginResponse(
                account,
                AccountConst.ACCESS_TOKEN_TYPE_BEARER,
                tokens.accessToken(),
                jwtProperties.getAccessTokenTtl(),
                tokens.refreshToken(),
                AccountConst.PROPOSED_REFRESH_TOKEN_TTL_DAYS * AccountConst.SECONDS_PER_DAY);
    }

    // Xoay vòng refresh token của phiên hiện tại rồi ánh xạ cặp token sang response.
    private RefreshResponse createRefreshResponse(AuthUserAccount account, AuthRefreshToken storedToken) {
        // Bước 1: Cấp token mới và cập nhật hash, thời hạn cho bản ghi phiên hiện tại.
        TokenPair tokens = rotateTokenPair(account, storedToken);

        // Bước 2: Ánh xạ access token cùng thời hạn của hai token sang response refresh.
        return accountAuthMapper.toRefreshResponse(
                AccountConst.ACCESS_TOKEN_TYPE_BEARER,
                tokens.accessToken(),
                jwtProperties.getAccessTokenTtl(),
                tokens.refreshToken(),
                AccountConst.PROPOSED_REFRESH_TOKEN_TTL_DAYS * AccountConst.SECONDS_PER_DAY);
    }

    // Tạo cặp token đăng nhập và lưu refresh token dưới dạng hash cho phiên mới.
    private TokenPair createLoginTokenPair(AuthUserAccount account) {
        // Bước 1: Sinh access token và refresh token ngẫu nhiên cho tài khoản.
        TokenPair tokens = generateTokenPair(account);

        // Bước 2: Tạo bản ghi phiên, lưu hash refresh token và trả cặp token cho response.
        AuthRefreshToken storedToken = new AuthRefreshToken();
        storedToken.setUserCode(account.getCode());
        replaceRefreshToken(storedToken, tokens.refreshToken());
        refreshTokenRepository.save(storedToken);
        return tokens;
    }

    // Sinh cặp token mới và thay refresh token trong bản ghi phiên đang hoạt động.
    private TokenPair rotateTokenPair(AuthUserAccount account, AuthRefreshToken storedToken) {
        // Bước 1: Sinh access token và refresh token mới cho tài khoản.
        TokenPair tokens = generateTokenPair(account);

        // Bước 2: Cập nhật hash cùng hạn dùng của phiên hiện tại rồi lưu lại.
        replaceRefreshToken(storedToken, tokens.refreshToken());
        refreshTokenRepository.save(storedToken);
        return tokens;
    }

    // Thay hash refresh token và gia hạn bản ghi phiên theo thời hạn cấu hình.
    private void replaceRefreshToken(AuthRefreshToken storedToken, String refreshToken) {
        // Bước 1: Lưu hash thay vì giá trị token có thể dùng để xác thực.
        storedToken.setTokenHash(hashRefreshToken(refreshToken));

        // Bước 2: Đặt thời điểm hết hạn mới theo thời gian UTC.
        storedToken.setExpiresAt(LocalDateTime.now(ZoneOffset.UTC)
                .plusDays(AccountConst.PROPOSED_REFRESH_TOKEN_TTL_DAYS));
    }

    // Sinh access JWT và refresh token ngẫu nhiên cho tài khoản.
    private TokenPair generateTokenPair(AuthUserAccount account) {
        // TODO [Bước 5.1]: Theo BR-RBAC-12, bỏ role, username và email khỏi JWT; chỉ giữ user_code ở sub cùng iss, iat, exp.
        // Bước 1: Ký access JWT với thông tin tài khoản, quyền và thời hạn từ cấu hình.
        Instant now = Instant.now();
        long accessTtl = jwtProperties.getAccessTokenTtl();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .issuer(jwtProperties.getIssuer())
                        .issuedAt(now)
                        .expiresAt(now.plusSeconds(accessTtl))
                        .subject(account.getCode())
                        .claim(PREFERRED_USERNAME, account.getUsername())
                        .claim(AccountConst.JWT_EMAIL_CLAIM, account.getEmail())
                        .claim(ROLES, authUserRepository.findRoleCodesByUserCode(account.getCode()))
                        .build())).getTokenValue();

        // Bước 2: Sinh refresh token ngẫu nhiên rồi trả về cùng access token.
        byte[] randomToken = new byte[AccountConst.REFRESH_TOKEN_RANDOM_BYTES];
        SECURE_RANDOM.nextBytes(randomToken);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomToken);
        return new TokenPair(accessToken, refreshToken);
    }

    // Băm refresh token để database không phải lưu giá trị có thể dùng lại để xác thực.
    private String hashRefreshToken(String token) {
        try {
            // Bước 1: Chỉ lưu hash SHA-256 dạng URL-safe để database không giữ token có thể dùng lại.
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(MessageDigest.getInstance(AccountConst.REFRESH_TOKEN_HASH_ALGORITHM).digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            // Bước 2: Báo lỗi cấu hình nếu môi trường không hỗ trợ thuật toán hash bắt buộc.
            throw new IllegalStateException(AccountConst.REFRESH_TOKEN_HASH_ALGORITHM_UNAVAILABLE_MESSAGE, exception);
        }
    }

    private record TokenPair(
            // JWT dùng để xác thực các request API.
            String accessToken,
            // Token ngẫu nhiên dùng một lần để gia hạn phiên.
            String refreshToken) {
    }

    // Kiểm tra request đăng ký và chuẩn hóa username/email trước khi lưu.
    private RegisterRequest validateRegist(RegisterRequest request){
        // Bước 1: Từ chối request bị thiếu.
        if (request == null) {
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }

        // Bước 2: Chuẩn hóa username/email và giữ nguyên password vì mật khẩu phân biệt chữ hoa/thường.
        return new RegisterRequest(
                request.username().trim().toLowerCase(Locale.ROOT),
                request.password(),
                request.email().trim().toLowerCase(Locale.ROOT)
        );
    }

    // Sinh mã tài khoản theo năm nghiệp vụ và sequence tương ứng.
    private String AccoutCodeGenerate(){
        // Bước 1: Lấy năm theo múi giờ nghiệp vụ để mốc UTC không làm lệch năm của mã tài khoản.
        LocalDate now = LocalDate.now(ZoneId.of(AccountConst.APP_TIME_ZONE));
        int year = now.getYear();

        // Bước 2: Lấy sequence của năm và định dạng thành mã tài khoản.
        long number = accountCodeSequenceRepository.nextValue(year);
        return String.format(
                Locale.ROOT,
                AccountConst.ACCOUNT_CODE_FORMAT,
                year,
                number
        );
    }
}
