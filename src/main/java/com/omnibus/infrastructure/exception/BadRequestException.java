package com.omnibus.infrastructure.exception;

import org.springframework.http.HttpStatus;
/**
 *  400 BadRequest 예외(잘못된 요청)
 */
public class BadRequestException extends BasicException{

    private final static HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
    
    public BadRequestException(String message) {
        super(message, httpStatus);
    }

}
