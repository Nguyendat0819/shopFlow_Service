package com.shopflow.feature.account.service.impl;

import com.shopflow.common.config.PasswordEncoderConfig;
import com.shopflow.common.exception.BusinessException;
import com.shopflow.feature.account.constant.AccountConst;
import com.shopflow.feature.account.constant.AccountErrorCode;
import com.shopflow.feature.account.constant.AccountStatus;
import com.shopflow.feature.account.entity.AuthUserAccount;
import com.shopflow.feature.account.model.request.AccountUpdateRequest;
import com.shopflow.feature.account.model.request.RegisterRequest;
import com.shopflow.feature.account.model.response.RegisterResponse;
import com.shopflow.feature.account.repository.custom.AuthUserAccountRepository;
import com.shopflow.feature.account.repository.custom.support.AccountCodeSequenceRepository;
import com.shopflow.feature.account.service.AccountAuthService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountAuthServiceImpl implements AccountAuthService {


    AuthUserAccountRepository authUserRepository;
    AccountCodeSequenceRepository accountCodeSequenceRepository;
    PasswordEncoderConfig passwordEncoderConfig;
    @Override
    public RegisterResponse regist(RegisterRequest request) {
        //Bước 1: Chuẩn hóa dữ liệu từ request về
        RegisterRequest validateRequest = validateRegist(request);
        // Bước 2: Kiểm tra dữ liêu username và emailtừ DB
        boolean existedUserName = authUserRepository.existsByUsernameAndIsDeleted(validateRequest.username(),AccountConst.NOT_DELETED);
        boolean existedEmail = authUserRepository.existsByEmailAndIsDeleted(validateRequest.email(),AccountConst.NOT_DELETED);
        if(existedUserName || existedEmail) {
            throw new BusinessException(AccountErrorCode.DUPLICATE_DATA);
        }

        // Bước 3: Tiến hành set giá tri
        AuthUserAccount account = new AuthUserAccount();
        account.setCode(AccoutCodeGenerate());
        account.setUsername(validateRequest.username());
        // mật khẩu sẽ được băm trước khi lưu vào database
        account.setPasswordHash(passwordEncoderConfig.passwordEncoder().encode(validateRequest.password()));
        account.setEmail(validateRequest.email());
        // mới đăng nhập thì created_by = "SYSTEM"
        account.setCreatedBy("SYSTEM");

        // Lưu tài khoản mới và kiểm tra xem nếu Db trả về lỗi -> trả lỗi ra
        AuthUserAccount savedAccount;
        try{
            savedAccount = authUserRepository.save(account);
        }catch(DataIntegrityViolationException e){
            throw new BusinessException(AccountErrorCode.DUPLICATE_DATA);
        }
        log.info("Tạo tài khoản thành công: {}", savedAccount.getCode());

        return new RegisterResponse(
                savedAccount.getCode(),
                savedAccount.getUsername(),
                savedAccount.getEmail(),
                savedAccount.getAccountStatus().name());
    }

    @Override
    public RegisterResponse updateAccount(AccountUpdateRequest request) {
        if (request == null || request.accountStatus() == null){
            log.warn("Từ chối cập nhật trạng thái tài khoản: request hoặc accountStatus bị thiếu");
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }
        AuthUserAccount account = authUserRepository.findByCodeAndIsDeleted(request.code(),AccountConst.NOT_DELETED)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy tài khoản khi cập nhật trạng thái: code={}", request.code());
                    return new BusinessException(AccountErrorCode.ACCOUNT_NOT_FOUND);
                });
        // Lấy trạng thái hiện tại
        AccountStatus accountStatusNow = account.getAccountStatus();
        // Kiểm tra trạng thái yêu cầu thay đổi trạng thái
        AccountStatus requestedStatus = request.accountStatus();

        // Kiểm tra luồng chuyển trạng thái.
        boolean transitionAllowed = switch (accountStatusNow) {
            case PENDING -> requestedStatus == AccountStatus.ACTIVE || requestedStatus == AccountStatus.DISABLED;
            case ACTIVE -> requestedStatus == AccountStatus.LOCKED || requestedStatus == AccountStatus.DISABLED;
            case LOCKED -> requestedStatus == AccountStatus.ACTIVE || requestedStatus == AccountStatus.DISABLED;
            case DISABLED -> requestedStatus == AccountStatus.ACTIVE;
        };

        // Kiểm tra trạng thái được thay đổi
        if (!transitionAllowed) {
            log.warn("Từ chối chuyển trạng thái tài khoản: code={}, from={}, to={}",
                    account.getCode(), accountStatusNow, requestedStatus);
            throw new BusinessException(AccountErrorCode.INVALID_STATUS_TRANSITION);
        }
        // Set trạng thái từ yêu cầu
        account.setAccountStatus(requestedStatus);
        // Cập nhật dữ liệu phụ theo trạng thái đích.
        if (requestedStatus == AccountStatus.ACTIVE) {
            account.setFailedLoginCount(AccountConst.FAILED_LOGIN_COUNT_RESET_VALUE);
            account.setLockedUntil(null);
        } else if (requestedStatus == AccountStatus.LOCKED || requestedStatus == AccountStatus.DISABLED) {
            // LOCKED từ thao tác quản trị là khóa vô thời hạn.
            account.setLockedUntil(null);
        }
        AuthUserAccount savedAccount = authUserRepository.save(account);
        log.info("Đã cập nhật trạng thái tài khoản: code={}, from={}, to={}",
                savedAccount.getCode(), accountStatusNow, savedAccount.getAccountStatus());
        return new RegisterResponse(savedAccount.getCode(),savedAccount.getUsername(),savedAccount.getEmail(),savedAccount.getAccountStatus().name());
    }

    // Hàm kiểm tra dữ liệu và chuẩn hóa về chữ thường
    private RegisterRequest validateRegist(RegisterRequest request){
        if (request == null) {
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }
        // Chuẩn hóa dữ liệu
        return new RegisterRequest(
                request.username().trim().toLowerCase(Locale.ROOT),
                request.password(),
                request.email().trim().toLowerCase(Locale.ROOT)
        );
    }

    //Hàm sinh mã cho Code
    private String AccoutCodeGenerate(){
        LocalDate now = LocalDate.now(ZoneId.of(AccountConst.APP_TIME_ZONE));
        int year = now.getYear();
        long number = accountCodeSequenceRepository.nextValue(year);
        return String.format(
                Locale.ROOT,
                "US-%d-%04d",
                year,
                number
        );
    }
}
