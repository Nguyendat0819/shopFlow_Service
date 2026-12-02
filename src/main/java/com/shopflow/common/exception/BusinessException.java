package com.shopflow.common.exception;


import com.shopflow.common.response.ResponseCode;

import java.util.Map;

public class BusinessException extends BaseException {
    public BusinessException(ResponseCode domainCode, Object ... args) {
        super(domainCode, args);
    }

    // Lỗi nghiệp vụ kèm lỗi theo từng trường (bấm Lưu một lần thấy mọi ô đỏ); map được trả ở data của phản hồi.
    public BusinessException(ResponseCode domainCode, Map<String, String> fieldErrors, Object... args) {
        super(domainCode, fieldErrors, args);
    }

    // Lỗi form lớn suy luôn câu toast từ map: mã chung nhận nguyên câu nên nối câu của từng ô, mã riêng của story
    // có câu cố định nên chỉ cần danh sách trường để log và để khuôn format bỏ qua.
    public static BusinessException ofFieldErrors(ResponseCode domainCode, Map<String, String> fieldErrors) {
        String sentence = domainCode.isSentenceArg()
                ? String.join("; ", fieldErrors.values())
                : String.join(", ", fieldErrors.keySet());
        return new BusinessException(domainCode, fieldErrors, sentence);
    }
}
