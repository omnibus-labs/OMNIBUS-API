package umonaz.omnibus.interior.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum InteriorErrorCode implements ErrorCode{

    INTERIOR_NOT_FOUND("INTERIOR-001", "해당 방 꾸미기(인테리어) 아이템을 찾을 수 없어요.", HttpStatus.BAD_REQUEST),
    INTERIOR_UN_SUPPORTED_OPTION("INTERIOR-002", "해당 방 꾸미기(인테리어) 아이템은 적용할 수 있는 옵션이 없습니다.", HttpStatus.BAD_REQUEST),
    INTERIOR_INVALID_TYPE("INTERIOR-003", "해당 타입의 방 꾸미기(인테리어) 아이템이 아닙니다.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    @Override
    public String code() {
        return this.code;
    }

    @Override
    public String message() {
        return this.message;
    }

    @Override
    public HttpStatus httpStatus() {
        return this.httpStatus;
    }

}
