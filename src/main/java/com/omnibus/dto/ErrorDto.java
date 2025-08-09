package com.omnibus.dto;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class ErrorDto {
    private final String message;
    private final HttpStatus httpStatus;

}
