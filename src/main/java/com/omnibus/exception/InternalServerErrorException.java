package com.omnibus.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class InternalServerErrorException extends BasicException{

    private static final HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    
    public InternalServerErrorException(String message) {
        super(message, httpStatus);

    }

}
