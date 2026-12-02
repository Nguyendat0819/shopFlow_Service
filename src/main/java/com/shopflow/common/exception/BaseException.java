package com.shopflow.common.exception;

import com.shopflow.common.response.DomainCode;
import com.shopflow.common.response.ResponseCode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.slf4j.helpers.MessageFormatter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class BaseException extends RuntimeException {
    ResponseCode domainCode;
    transient Object[] args;
    // Khoá là đường dẫn trường như Bean Validation (members[2].timeFrom), giá trị là câu lỗi cho người dùng;
    // rỗng nghĩa là lỗi không gắn vào ô nào nên bộ xử lý lỗi không trả data.
    transient Map<String, String> fieldErrors;

    // Dựng câu thông báo từ mẫu của mã lỗi và giữ lại tham số để bộ xử lý lỗi định dạng lại khi trả về.
    protected BaseException(ResponseCode domainCode, Object... args) {
        this(domainCode, null, args);
    }

    // Bản có lỗi theo trường: giữ bản sao có thứ tự của map để câu lỗi trả về theo đúng thứ tự trường trên form.
    protected BaseException(ResponseCode domainCode, Map<String, String> fieldErrors, Object... args) {
        super(domainCode.format(args));
        this.domainCode = domainCode;
        this.args = args;
        this.fieldErrors = fieldErrors == null || fieldErrors.isEmpty() ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }
}
