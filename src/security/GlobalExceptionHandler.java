package security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Xử lý tập trung lỗi Token hết hạn
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Map<String, Object>> handleExpiredJwtException(ExpiredJwtException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "AUTH_FAILED");
        response.put("message", "Token has expired");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    // Xử lý tập trung lỗi Chữ ký token không hợp lệ
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<Map<String, Object>> handleSignatureException(SignatureException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "AUTH_FAILED");
        response.put("message", "Invalid token signature");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    // Xử lý tập trung lỗi Token sai định dạng
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<Map<String, Object>> handleMalformedJwtException(MalformedJwtException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "AUTH_FAILED");
        response.put("message", "Malformed token structure");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    // Fallback handler cho các ngoại lệ hệ thống khác
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", "SYSTEM_ERROR");
        response.put("message", "An unexpected system error occurred: " + ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
