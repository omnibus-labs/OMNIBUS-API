package umonaz.omnibus.advice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import umonaz.omnibus.common.BusinessException;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.response.ErrorDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiEntity<?>> handleBusinessException(BusinessException ex) {
        return ResponseEntity.status(ex.getErrorCode().httpStatus())
                             .body(ApiEntity.fail(ErrorDto.of(ex.getMessage(), ex.getErrorCode().code())));
    } 
}
