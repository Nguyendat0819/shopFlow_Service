package com.shopflow.feature.account.constant;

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
    public static final int PROPOSED_REFRESH_TOKEN_REUSE_GRACE_SECONDS = 10;
    public static final int PROPOSED_MAX_ACTIVE_SESSIONS_PER_ACCOUNT = 5;
    public static final int PROPOSED_REFRESH_TOKEN_RETENTION_DAYS = 30;

    // Thông số phiên và cache theo luồng thiết kế trong tài liệu.
    public static final int REFRESH_TOKEN_RANDOM_BYTES = 32;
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
