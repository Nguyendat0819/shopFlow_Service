package com.shopflow.feature.account.constant;

import com.shopflow.common.response.ResponseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum RoleErrorCode implements ResponseCode {
    // Role không tồn tại hoặc đã bị vô hiệu hóa.
    ROLE_NOT_FOUND("RL-001", "Không tìm thấy vai trò: {}", HttpStatus.NOT_FOUND),
    // Mã role đã được sử dụng.
    ROLE_CODE_ALREADY_EXISTS("RL-002", "Mã vai trò đã tồn tại.", HttpStatus.CONFLICT),
    // Tên role đã được sử dụng.
    ROLE_NAME_ALREADY_EXISTS("RL-003", "Tên vai trò đã tồn tại.", HttpStatus.CONFLICT),
    // Người thực hiện không có quyền quản lý role.
    ROLE_PERMISSION_FORBIDDEN("RL-004", "Bạn không có quyền thực hiện chức năng này.", HttpStatus.FORBIDDEN),
    // Role đã bị thay đổi bởi một thao tác khác.
    ROLE_CONCURRENT_UPDATE(
            "RL-005",
            "Dữ liệu đã bị thay đổi bởi thao tác khác, vui lòng tải lại và thử lại.",
            HttpStatus.CONFLICT
    ),
    // Thao tác không hợp lệ với trạng thái hiện tại của role.
    ROLE_STATE_CONFLICT(
            "RL-006",
            "Không thể thực hiện thao tác với trạng thái vai trò hiện tại: {}",
            HttpStatus.CONFLICT
    );

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public boolean isSentenceArg() {
        return false;
    }
}
