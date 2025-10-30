package com.omnibus.infrastructure.exception;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.omnibus.core.dto.ErrorDto;

import lombok.Getter;

@Getter
public class BasicException extends RuntimeException{

    @JsonIgnore
    private final HttpStatus httpStatus;

    public BasicException(final String message,final HttpStatus httpStatus){
        super(message);
        this.httpStatus = httpStatus;
    }

    public BasicException(String message, Throwable cause,final HttpStatus httpStatus) {
        super(message, cause);
        this.httpStatus = httpStatus;
    }

    public ErrorDto<String> errorDto(){
        return ErrorDto.of(getMessage(), httpStatus);
    }
}
