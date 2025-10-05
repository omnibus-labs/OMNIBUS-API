package com.omnibus.core;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.validation.BindingResult;


public class ExceptionProvider {
    public static Map<String, String> toMap(BindingResult bindingResult){
        return bindingResult.getFieldErrors()
                            .stream()
                            .collect(
                                Collectors
                                    .toMap(
                                        fieldError -> fieldError.getField(),
                                        fieldError -> fieldError.getDefaultMessage(),
                                        (existing, replacement) -> existing
                                    ));
    }

    public static String toString(List<? extends MessageSourceResolvable> messageSourceResolvable){
        return messageSourceResolvable.stream()
                                      .map(arg -> arg.getDefaultMessage())
                                      .findAny()
                                      .orElse("유효성 검증에 실패했습니다.");

    }
}
