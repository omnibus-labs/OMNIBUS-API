package com.omnibus.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 *  400 BadRequest 예외(잘못된 요청)
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends BasicException{

    private final static HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
    
    public BadRequestException(String message) {
        super(message, httpStatus);
    }

}
