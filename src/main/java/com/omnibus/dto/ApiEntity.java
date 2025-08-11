package com.omnibus.dto;

import java.util.Optional;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class ApiEntity<T>{
    private final Optional<T> data;
    private final boolean success;
    private final Optional<ErrorDto<T>> error;

    public static <T> ApiEntity<T> ok(T data){
        return new ApiEntity<T>(Optional.of(data),true, Optional.empty());
    }

    public static <T> ApiEntity<T> fail(ErrorDto<T> errorDto){
        return new ApiEntity<>(Optional.empty(), false, Optional.of(errorDto));
    }
} 
