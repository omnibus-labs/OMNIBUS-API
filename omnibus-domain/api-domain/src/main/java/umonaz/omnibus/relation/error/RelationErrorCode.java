package umonaz.omnibus.relation.error;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor( access =  AccessLevel.PACKAGE )
public enum RelationErrorCode implements ErrorCode{
    LIMIT_EXCEEDED("RELATION_LIMIT_EXCEEDED", "인연은 최대 50명까지 맺을 수 있습니다.", HttpStatus.BAD_REQUEST ),
    ALREADY_REGISTERED("ALREADY_REGISTERED", "이미 등록된 인연입니다.", HttpStatus.BAD_REQUEST );
    
    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
       return code;
    }

    @Override
    public String message() {
        return message;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }

}
