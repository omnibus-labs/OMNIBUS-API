package com.omnibus.infrastructure.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.omnibus.infrastructure.validator.ExistDoorDecorationValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.METHOD,ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistDoorDecorationValidator.class)
public @interface ExistDoorDecoration {
    
    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
