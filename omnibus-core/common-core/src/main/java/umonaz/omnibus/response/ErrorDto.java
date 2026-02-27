package umonaz.omnibus.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class ErrorDto<T> {
    private final T message;
    
    private final String errorCode;

    public static <T> ErrorDto<T> of(final T message ,final String errorCode){
        return new ErrorDto<T>(message, errorCode);
    }
}
