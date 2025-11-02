package com.omnibus.infrastructure.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.omnibus.infrastructure.validator.ExistInteriorValidator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD,ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistInteriorValidator.class)
public @interface ExistInterior {

    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
