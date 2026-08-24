package umonaz.omnibus.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class ErrorDto<T> {
    private final T message;

    private final String errorCode;

    /**
     * 안내 문구만으로는 부족한 예외가 클라이언트에 넘기는 부가 정보.
     *
     * <p>대부분의 예외는 채우지 않으므로 값이 없으면 응답에서 아예 빠진다. 기존 에러 응답의 형태는 그대로다.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Object data;

    public static <T> ErrorDto<T> of(final T message, final String errorCode) {
        return new ErrorDto<T>(message, errorCode, null);
    }

    public static <T> ErrorDto<T> of(final T message, final String errorCode, final Object data) {
        return new ErrorDto<T>(message, errorCode, data);
    }
}
