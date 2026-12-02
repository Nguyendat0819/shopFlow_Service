package com.shopflow.common.exception;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.response.ApiResponseFactory;
import com.shopflow.common.response.DomainCode;
import com.shopflow.common.response.ResponseCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ApiResponseFactory apiResponseFactory;

    // Chuyển lỗi nghiệp vụ thành response chuẩn và giữ lại lỗi theo trường nếu có.
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ApiResponse<?>> handleBusiness(BaseException e) {
        ResponseCode domainCode = e.getDomainCode();
        // Nhiều chỗ ném cùng một mã chung nên log phải nói được mã, đường dẫn và dòng code đã ném;
        // requestId, username, traceId đã nằm trong khuôn log của logging.pattern.level nên không lặp lại ở đây.
        log.warn("handleBusiness: code={} ({}), status={}, request={}, msg={}, fields={}, at={}",
                domainCode.getCode(), codeName(domainCode), domainCode.getHttpStatus().value(),
                requestLine(), e.getMessage(), e.getFieldErrors().keySet(), throwSite(e));
        // Chỉ lỗi gắn theo từng ô mới trả map ở data; lỗi thường giữ data rỗng đúng như trước.
        ApiResponse<?> body = e.getFieldErrors().isEmpty()
                ? apiResponseFactory.error(domainCode,e.getArgs())
                : apiResponseFactory.of(domainCode, e.getFieldErrors(), e.getArgs());
        return ResponseEntity
                .status(domainCode.getHttpStatus())
                .body(body);
    }

    // Trả HTTP 403 khi Spring Security từ chối quyền truy cập.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDenied(AccessDeniedException exception) {
        log.warn("Từ chối truy cập: {}", exception.getMessage());
        ApiResponse<?> body = apiResponseFactory.error(DomainCode.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    // Trả HTTP 401 khi quá trình xác thực không thành công.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthentication(AuthenticationException exception) {
        log.warn("Xác thực thất bại: {}", exception.getMessage());
        ApiResponse<?> body = apiResponseFactory.error(DomainCode.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // Gom lỗi Bean Validation theo tên trường để giao diện hiển thị đúng vị trí cần sửa.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleBodyValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));

        ApiResponse<?> body = apiResponseFactory.of(
                DomainCode.VALIDATION_ERROR,
                fieldErrors,
                String.join(",", fieldErrors.keySet()));
        return ResponseEntity.status(DomainCode.VALIDATION_ERROR.getHttpStatus()).body(body);
    }

    // Gom lỗi validate tham số URL hoặc tham số truy vấn theo đường dẫn thuộc tính.
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<?>> handleParameterValidation(ConstraintViolationException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));

        ApiResponse<?> body = apiResponseFactory.of(
                DomainCode.VALIDATION_ERROR,
                fieldErrors,
                String.join(",", fieldErrors.keySet()));
        return ResponseEntity.status(DomainCode.VALIDATION_ERROR.getHttpStatus()).body(body);
    }

    // Ẩn chi tiết lỗi ngoài dự kiến khỏi response và ghi đầy đủ ngoại lệ vào log.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleUnexpected(Exception exception) {
        log.error("Lỗi hệ thống ngoài dự kiến", exception);
        ApiResponse<?> body = apiResponseFactory.error(DomainCode.INTERNAL_ERROR);
        return ResponseEntity.status(DomainCode.INTERNAL_ERROR.getHttpStatus()).body(body);
    }

    // Trả tên enum để phân biệt các mã nghiệp vụ có thể dùng chung mã số trong log.
    private String codeName(ResponseCode code) {
        return code instanceof Enum<?> e ? e.name() : code.getClass().getSimpleName();
    }

    // Đưa method và URI vào log; lỗi từ tác vụ nền không có request nên trả "-".
    private String requestLine() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            HttpServletRequest request = servletAttributes.getRequest();
            return request.getMethod() + " " + request.getRequestURI();
        }
        return "-";
    }

    // Bỏ qua constructor ngoại lệ để log trỏ tới dòng nghiệp vụ đã tạo lỗi.
    private String throwSite(Throwable e) {
        StackTraceElement[] stack = e.getStackTrace();
        for (StackTraceElement frame : stack) {
            if (!frame.getClassName().startsWith("com.shopflow.common.exception.")) {
                return frame.toString();
            }
        }
        return stack.length == 0 ? "-" : stack[0].toString();
    }
}
