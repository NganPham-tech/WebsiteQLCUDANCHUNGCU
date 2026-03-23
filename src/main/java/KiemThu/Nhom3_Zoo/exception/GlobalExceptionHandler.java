package KiemThu.Nhom3_Zoo.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * API JSON (@ResponseBody): trả về {@code { "message": "..." }} với HTTP 400 cho lỗi nghiệp vụ / validation.
 * FE Ajax (SweetAlert2, fetch): đọc {@code response.json().message}.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /** CustomException và BusinessRuleException (kế thừa) — ví dụ cập nhật căn hộ, trùng số phòng, ... */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<Map<String, Object>> handleCustomException(CustomException e) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", e.getMessage());
        if (e instanceof BusinessRuleException) {
            body.put("error", "BUSINESS_RULE");
        }
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(Map.of("message", errorMessage));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        return ResponseEntity.internalServerError().body(Map.of("message", "Đã xảy ra lỗi hệ thống: " + e.getMessage()));
    }
}
