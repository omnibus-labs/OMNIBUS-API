package umonaz.omnibus.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import umonaz.omnibus.common.validator.ExistDoorDecorationValidator;

@Target({ElementType.METHOD,ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistDoorDecorationValidator.class)
public @interface ExistDoorDecoration {
    
    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
