package com.omnibus.exception.exceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.omnibus.dto.ApiEntity;
import com.omnibus.dto.ErrorDto;
import com.omnibus.utils.ExceptionUtil;

@RestControllerAdvice
public class DefaultExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(code = HttpStatus.BAD_REQUEST)
    public ApiEntity<?> defaultValidationExceptionHandle(MethodArgumentNotValidException exceptionInformation){
        System.out.println(ExceptionUtil.toMap(exceptionInformation.getBindingResult()));
        return ApiEntity.fail(ErrorDto.of(ExceptionUtil.toMap(exceptionInformation.getBindingResult()), HttpStatus.BAD_REQUEST));
    }
}
