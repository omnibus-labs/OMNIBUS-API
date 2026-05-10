package umonaz.omnibus.global.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import umonaz.omnibus.global.validator.ExistDoorDecorationValidator;

@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistDoorDecorationValidator.class)
public @interface ExistDoorDecoration {

    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
