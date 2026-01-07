package umonaz.omnibus.error;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.constant.error.ErrorCode;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum AssetWorkerErrorCode implements ErrorCode{

    ASSET_WORKER_ERROR("ASSET-WORKER-001", "이미지 처리 중 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);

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
