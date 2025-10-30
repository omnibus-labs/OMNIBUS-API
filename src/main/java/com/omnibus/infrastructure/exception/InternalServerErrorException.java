package com.omnibus.infrastructure.exception;

import org.springframework.http.HttpStatus;

public class InternalServerErrorException extends BasicException{

    private static final HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    
    public InternalServerErrorException(String message) {
        super(message, httpStatus);

    }

}
