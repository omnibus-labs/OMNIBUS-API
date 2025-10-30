package com.omnibus.presentation.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import com.omnibus.core.ExceptionProvider;
import com.omnibus.core.dto.ApiEntity;
import com.omnibus.core.dto.ErrorDto;
import com.omnibus.infrastructure.exception.BasicException;
import com.omnibus.infrastructure.exception.ForbiddenException;
import com.omnibus.infrastructure.exception.NotFoundException;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class DefaultExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ApiEntity<?> defaultValidationExceptionHandle(MethodArgumentNotValidException exceptionInformation){
        return ApiEntity.fail(ErrorDto.of(ExceptionProvider.toMap(exceptionInformation.getBindingResult()), HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ApiEntity<?> constraintViolationHandle(ConstraintViolationException constraintViolationException){
        return ApiEntity.fail(ErrorDto.of(constraintViolationException.getLocalizedMessage(), HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(BasicException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiEntity<?>> badRequestExceptionHandle(BasicException basicException){
        return ResponseEntity.status(basicException.getHttpStatus()).body(ApiEntity.fail(basicException.errorDto()));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ApiEntity<?> defaultHandlerMethodValidationException(HandlerMethodValidationException exceptionInformation){
        return ApiEntity.fail(ErrorDto.of(ExceptionProvider.toString(exceptionInformation.getAllErrors()), HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiEntity<?> globalExceptionHandle(Exception exception){
        Throwable root = org.springframework.core.NestedExceptionUtils.getMostSpecificCause(exception);
        log.error("[ROOT_CAUSE] {}: {}", root.getClass().getName(), root.getMessage(), root);

        return ApiEntity.fail(ErrorDto.of("예기치 않은 오류가 발생했습니다", HttpStatus.INTERNAL_SERVER_ERROR));
    }


    /**
     * NotFoundException 처리
     * 리소스를 찾을 수 없는 경우 404 상태 코드 반환
     */
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(code = HttpStatus.NOT_FOUND)
    public ApiEntity<?> notFoundExceptionHandle(NotFoundException exception){
        return ApiEntity.fail(ErrorDto.of(exception.getMessage(), HttpStatus.NOT_FOUND));
    }

    /**
     * ForbiddenException 처리
     * 권한이 없는 요청에 대해 403 상태 코드 반환
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(code = HttpStatus.FORBIDDEN)
    public ApiEntity<?> forbiddenExceptionHandle(ForbiddenException exception){
        return ApiEntity.fail(ErrorDto.of(exception.getMessage(), HttpStatus.FORBIDDEN));
    }
}
