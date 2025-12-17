package umonaz.omnibus.advice;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.validation.ConstraintViolationException;
import umonaz.omnibus.common.BusinessException;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.response.ErrorDto;
import umonaz.omnibus.utils.ExceptionMapper;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //기본 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiEntity<?>> handleBusinessException(BusinessException ex) {
        return ResponseEntity.status(ex.getErrorCode().httpStatus())
                             .body(ApiEntity.fail(ErrorDto.of(ex.getMessage(), ex.getErrorCode().code())));
    } 

    // Spring MVC 컨트롤러에서 DTO 객체의 필드 유효성 검사 시 발생하는 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest()
                             .body(ExceptionMapper.toMap(ex.getBindingResult()));
    }

    // Spring의 유효성 검사 프레임워크가 서비스 계층, 엔티티 등에서 직접 Bean Validation API를 호출할 때 발생하는 예외 처리
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<String> handleConstraintViolationException(ConstraintViolationException ex){
        return ResponseEntity.badRequest()
                             .body(ex.getLocalizedMessage());
    }
}
