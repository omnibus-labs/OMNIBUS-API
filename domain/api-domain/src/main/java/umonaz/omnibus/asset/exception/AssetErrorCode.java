package umonaz.omnibus.asset.exception;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import umonaz.omnibus.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum AssetErrorCode implements ErrorCode {
    IMAGE_NOT_FOUND("ASSET-001", "해당 리소스(이미지)를 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    ASSET_CONVERT_ERROR("ASSET-002", "리소스(이미지) 변환 중 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    ASSET_NOT_OWNED("ASSET-003", "본인이 업로드한 리소스가 아닙니다.", HttpStatus.FORBIDDEN),
    ASSET_NOT_IMAGE("ASSET-004", "이미지 리소스가 아닙니다.", HttpStatus.BAD_REQUEST);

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
