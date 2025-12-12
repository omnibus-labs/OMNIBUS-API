package umonaz.omnibus.common;

import org.springframework.http.HttpStatus;
public interface ErrorCode {

    public String code();
    
    public String message();

    public HttpStatus httpStatus();
} 
