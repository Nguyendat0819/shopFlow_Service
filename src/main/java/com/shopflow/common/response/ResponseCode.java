package com.shopflow.common.response;

import org.slf4j.helpers.MessageFormatter;
import org.springframework.http.HttpStatus;

public interface ResponseCode {
    // Mã trả cho FE, dạng SSV-<số>.
    String getCode();

    // HTTP status để ApiResponseFactory và bộ xử lý lỗi suy ra mã HTTP trả về.
    HttpStatus getHttpStatus();

    // Câu mẫu; {} là chỗ điền tham số.
    String getMessage();

    // true: mã chung nhận nguyên câu cụ thể ở tham số đầu, không bọc tiền tố.
    boolean isSentenceArg();

    // Câu trả về theo tham số: mã chung lấy nguyên câu ở tham số đầu (trống thì câu mặc định),
    // mã khác điền {} theo tham số. Viết một lần ở đây để enum của phân hệ không chép lại.
    default String format(Object... args) {
        boolean noArgs = args == null || args.length == 0 || (args.length == 1 && args[0] == null);
        if (isSentenceArg()) {
            return noArgs || String.valueOf(args[0]).isBlank() ? getMessage() : String.valueOf(args[0]);
        }
        if (noArgs) {
            return getMessage().replace("{}", "").trim();
        }
        return MessageFormatter.arrayFormat(getMessage(), args).getMessage();
    }
}
