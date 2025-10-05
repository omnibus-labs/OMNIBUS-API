package com.omnibus.core;

import java.util.Map;
import java.util.stream.Collectors;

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
}
