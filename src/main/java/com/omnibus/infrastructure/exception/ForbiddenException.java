package com.omnibus.infrastructure.exception;

/**
 * 403 Forbidden 예외
 * 권한이 없는 요청에 대해 발생하는 예외
 */
public class ForbiddenException extends RuntimeException {
    
    public ForbiddenException(String message) {
        super(message);
    }
    
    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}