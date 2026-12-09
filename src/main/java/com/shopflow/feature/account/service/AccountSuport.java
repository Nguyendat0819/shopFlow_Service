package com.shopflow.feature.account.service;

import com.shopflow.common.exception.BusinessException;
import com.shopflow.common.util.StringUtil;
import com.shopflow.feature.account.constant.AccountErrorCode;

import java.text.Normalizer;
import java.util.Locale;

// Tiện ích kiểm tra và làm sạch dữ liệu đầu vào dùng chung cho các service trong module Account.
public final class AccountSuport {

    private AccountSuport() {
    }

    // Kiểm tra object bắt buộc (ví dụ request, enum) khác null; nếu null ném AUTH-007.
    public static <T> T requireNonNull(T value) {
        // Bước 1: Từ chối dữ liệu bắt buộc bị thiếu.
        if (value == null) {
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }
        // Bước 2: Trả lại dữ liệu đã xác nhận tồn tại.
        return value;
    }

    // Làm sạch chuỗi tùy chọn: chuẩn hóa Unicode NFC, cắt khoảng trắng/ký tự ẩn 2 đầu; rỗng thì trả null.
    public static String cleanNullable(String value) {
        // Bước 1: Giữ null để caller tự xử lý trường tùy chọn.
        if (value == null) {
            return null;
        }
        // Bước 2: Chuẩn hóa Unicode và loại ký tự ẩn trước khi kiểm tra nội dung.
        String cleaned = StringUtil.stripInvisible(Normalizer.normalize(value, Normalizer.Form.NFC));
        // Bước 3: Chuyển chuỗi rỗng sau khi làm sạch thành null.
        return cleaned == null || cleaned.isEmpty() ? null : cleaned;
    }

    // Làm sạch chuỗi bắt buộc (ví dụ code, tên hiển thị); null hoặc toàn khoảng trắng thì ném AUTH-007.
    public static String requireText(String value) {
        // Bước 1: Làm sạch chuỗi trước khi áp dụng ràng buộc bắt buộc.
        String cleaned = cleanNullable(value);
        // Bước 2: Từ chối kết quả rỗng.
        if (cleaned == null) {
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }
        // Bước 3: Trả về chuỗi đã làm sạch.
        return cleaned;
    }

    // Chuẩn hóa chuỗi định danh không phân biệt hoa thường (username, email): cắt khoảng trắng/ký tự ẩn và hạ chữ thường.
    public static String requireLowercase(String value) {
        // Bước 1: Làm sạch và xác nhận định danh không rỗng.
        // Bước 2: Chuẩn hóa chữ thường để so khớp thống nhất trong database.
        return requireText(value).toLowerCase(Locale.ROOT);
    }

    // Kiểm tra mật khẩu bắt buộc có nội dung nhưng TUYỆT ĐỐI không trim hay biến đổi ký tự mật khẩu gốc.
    public static String requirePassword(String password) {
        // Bước 1: Từ chối mật khẩu thiếu hoặc chỉ chứa khoảng trắng.
        if (password == null || password.isBlank()) {
            throw new BusinessException(AccountErrorCode.INVALID_DATA);
        }
        // Bước 2: Giữ nguyên ký tự mật khẩu để xác thực chính xác giá trị người dùng gửi.
        return password;
    }

    // Chuẩn hóa tên/từ khóa tìm kiếm không dấu, gộp khoảng trắng, chữ thường theo BR-SRC-03; trống thì trả null.
    public static String normalizeSearchText(String value) {
        // Bước 1: Loại giá trị null hoặc rỗng sau khi làm sạch.
        String cleaned = cleanNullable(value);
        if (cleaned == null) {
            return null;
        }
        // Bước 2: Chuẩn hóa dấu và khoảng trắng theo quy tắc tìm kiếm.
        String normalized = StringUtil.normalizeVi(cleaned);
        // Bước 3: Trả null cho kết quả rỗng, nếu không thì chuẩn hóa về chữ thường.
        return normalized == null || normalized.isEmpty() ? null : normalized.toLowerCase(Locale.ROOT);
    }
}
