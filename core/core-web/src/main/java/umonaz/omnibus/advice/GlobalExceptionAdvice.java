package umonaz.omnibus.advice;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.response.ErrorDto;
import umonaz.omnibus.users.exception.StorageQuotaExceededException;
import umonaz.omnibus.utils.ExceptionMapper;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionAdvice {

    @ExceptionHandler(StorageQuotaExceededException.class)
    public ResponseEntity<ApiEntity<?>> handleStorageQuotaExceededException(StorageQuotaExceededException ex) {
        log.warn(
                "[StorageQuotaExceeded] used={} total={} required={}",
                ex.getUsedStorage(),
                ex.getTotalStorage(),
                ex.getRequiredBytes());
        return ResponseEntity.status(ex.getErrorCode().httpStatus())
                .body(ApiEntity.fail(ErrorDto.of(
                        ex.getMessage(),
                        ex.getErrorCode().code(),
                        Map.of(
                                "usedStorage", ex.getUsedStorage(),
                                "totalStorage", ex.getTotalStorage(),
                                "requiredBytes", ex.getRequiredBytes(),
                                "availableBytes", ex.getAvailableBytes()))));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiEntity<?>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof BusinessException businessException) {
                return handleBusinessException(businessException);
            }
        }

        log.warn("[HttpMessageNotReadable] {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiEntity.fail(ErrorDto.of("요청 본문을 읽을 수 없습니다.", "MALFORMED_REQUEST")));
    }

    // 기본 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiEntity<?>> handleBusinessException(BusinessException ex) {
        log.warn("[BusinessException] code={} message={}", ex.getErrorCode().code(), ex.getMessage());
        return ResponseEntity.status(ex.getErrorCode().httpStatus())
                .body(ApiEntity.fail(
                        ErrorDto.of(ex.getMessage(), ex.getErrorCode().code())));
    }

    // Spring MVC 컨트롤러에서 DTO 객체의 필드 유효성 검사 시 발생하는 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(ExceptionMapper.toMap(ex.getBindingResult()));
    }

    // Spring의 유효성 검사 프레임워크가 서비스 계층, 엔티티 등에서 직접 Bean Validation API를 호출할 때 발생하는 예외 처리
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiEntity<?>> handleHandlerMethodNotValidException(HandlerMethodValidationException ex) {
        return ResponseEntity.badRequest()
                .body(ApiEntity.fail(ErrorDto.of(ExceptionMapper.toString(ex.getAllErrors()), "VALIDATION_ERROR")));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiEntity<?>> handleConstraintViolationException(ConstraintViolationException ex) {
        return ResponseEntity.badRequest().body(ApiEntity.fail(ErrorDto.of(ex.getMessage(), "VALIDATION_ERROR")));
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public ResponseEntity<ApiEntity<?>> handleServletRequestBindingException(ServletRequestBindingException ex) {
        log.warn("[ServletRequestBinding] {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiEntity.fail(ErrorDto.of(ex.getMessage(), "VALIDATION_ERROR")));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiEntity<?>> badCredentialsException(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiEntity.fail(ErrorDto.of(ex.getMessage(), "INVALID_NICE_AUTH_REQUEST")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiEntity<?>> exception(Exception ex) {
        log.error("[UnhandledException] {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiEntity.fail(ErrorDto.of("오류가 발생했습니다. 잠시 후 다시 시도해주세요.", "INTERNAL_SERVER_ERROR")));
    }

    // 존재하지 않는 URL로 접근 시 -> NoHandlerFoundException 예외 발생 핸들링
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiEntity<?>> handleNoHandlerFoundException() {
        return ResponseEntity.status(404)
                .body(ApiEntity.fail(ErrorDto.of("지원하지 않는 API 입니다.", "NOT_SUPPORTED_REQUEST")));
    }

    // 존재하지 않는 리소스 접근 시
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiEntity<?>> handleNoResourceFoundException() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiEntity.fail(ErrorDto.of("지원하지 않는 요청 입니다.", "NOT_SUPPORTED_REQUEST")));
    }
}
