package umonaz.omnibus.api.common.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import umonaz.omnibus.api.common.validator.ExistInteriorValidator;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistInteriorValidator.class)
public @interface ExistInterior {

    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
