package com.shopflow.feature.account.constant;

import java.time.Duration;

public final class AccountConst {

    // Ngăn tạo đối tượng từ lớp chỉ chứa hằng số.
    private AccountConst() {
    }


    // Múi giờ duy nhất của hệ thống.
    public static final String APP_TIME_ZONE = "Asia/Ho_Chi_Minh";

    // Giá trị lưu trong cột is_deleted dùng chung của các bảng Account.
    public static final int NOT_DELETED = 0;
    public static final int DELETED = 1;

    // Tác nhân hệ thống và dấu phân cách của mã permission theo quy ước module:resource:action.
    public static final String SYSTEM_ACTOR = "SYSTEM";
    public static final String PERMISSION_CODE_SEPARATOR = ":";

    // Route fragments được dùng chung giữa controller và cấu hình phân quyền HTTP.
    public static final String AUTH_API_BASE_PATH = "/api/auth";
    public static final String AUTH_REGISTER_PATH = "/register";
    public static final String AUTH_UPDATE_ACCOUNT_PATH = "/updateAccount";
    public static final String AUTH_LOGIN_PATH = "/login";
    public static final String AUTH_REFRESH_PATH = "/refresh";
    public static final String AUTH_LOGOUT_PATH = "/logout";
    public static final String AUTH_CURRENT_USER_PATH = "/me";
    public static final String AUTH_FORGOT_PASSWORD_PATH = "/forgot-password";
    public static final String AUTH_RESET_PASSWORD_PATH = "/reset-password";

    // Route dùng chung Api và controller
    public static final String ROLE_API_BASE_PATH = "/api/admin/roles";

    // Mã tài khoản gồm tiền tố, năm nghiệp vụ và số thứ tự trong năm.
    public static final String ACCOUNT_CODE_FORMAT = "US-%d-%04d";

    // Giới hạn dữ liệu đã chốt trong tài liệu nghiệp vụ.
    public static final int EMAIL_MAX_LENGTH = 254;
    public static final int STATUS_CHANGE_REASON_MAX_LENGTH = 500;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int MAX_ACTIVE_ADDRESSES_PER_ACCOUNT = 10;
    public static final int MAX_MENU_DEPTH = 3;
    public static final int ACCOUNT_CODE_GENERATION_MAX_RETRIES = 3;

    // Các giá trị bảo mật này là phương án trong tài liệu, cần cập nhật nếu nhóm đổi chính sách.
    public static final int PROPOSED_USERNAME_MIN_LENGTH = 4;
    public static final int PROPOSED_USERNAME_MAX_LENGTH = 32;
    public static final int PROPOSED_PASSWORD_MIN_BYTES = 8;
    public static final int PROPOSED_PASSWORD_MAX_BYTES = 72;
    public static final int PROPOSED_LOGIN_FAILURE_LIMIT = 5;
    public static final int PROPOSED_LOGIN_LOCK_DURATION_MINUTES = 15;
    public static final int PROPOSED_LOGIN_RATE_LIMIT_PER_IP_PER_MINUTE = 20;
    public static final int PROPOSED_REFRESH_TOKEN_TTL_DAYS = 7;
    public static final long SECONDS_PER_DAY = Duration.ofDays(1).toSeconds();
    public static final int PROPOSED_REFRESH_TOKEN_REUSE_GRACE_SECONDS = 10;
    public static final int PROPOSED_MAX_ACTIVE_SESSIONS_PER_ACCOUNT = 5;
    public static final int PROPOSED_REFRESH_TOKEN_RETENTION_DAYS = 30;

    // Thông số phiên và cache theo luồng thiết kế trong tài liệu.
    public static final int REFRESH_TOKEN_RANDOM_BYTES = 32;
    // Quy ước cho response token và thuật toán băm refresh token trước khi lưu.
    public static final String ACCESS_TOKEN_TYPE_BEARER = "Bearer";
    public static final String JWT_EMAIL_CLAIM = "email";
    public static final String REFRESH_TOKEN_HASH_ALGORITHM = "SHA-256";
    public static final String REFRESH_TOKEN_HASH_ALGORITHM_UNAVAILABLE_MESSAGE = "SHA-256 không khả dụng";
    public static final int REFRESH_TOKEN_CLEANUP_BATCH_SIZE = 1000;
    public static final int ACCOUNT_SECURITY_CACHE_TTL_SECONDS = 60;

    // Giá trị ghi vào revoked_reason khi refresh token bị thu hồi.
    public static final String TOKEN_REVOKED_REASON_LOGOUT = "LOGOUT";
    public static final String TOKEN_REVOKED_REASON_ROTATED = "ROTATED";
    public static final String TOKEN_REVOKED_REASON_REUSE_DETECTED = "REUSE_DETECTED";
    public static final String TOKEN_REVOKED_REASON_PASSWORD_CHANGED = "PASSWORD_CHANGED";
    public static final String TOKEN_REVOKED_REASON_STATUS_CHANGE = "STATUS_CHANGE";


    public static final int FAILED_LOGIN_COUNT_RESET_VALUE = 0;
}
