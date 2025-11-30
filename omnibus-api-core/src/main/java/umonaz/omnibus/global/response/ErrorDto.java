package umonaz.omnibus.global.response;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class ErrorDto<T> {
    private final T data;
    @JsonIgnore
    private final HttpStatus httpStatus;

    public static <T> ErrorDto<T> of(final T data ,final HttpStatus httpStatus){
        return new ErrorDto<T>(data, httpStatus);
    }
}
