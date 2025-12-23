package umonaz.omnibus.api.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import umonaz.omnibus.api.common.validator.ExistTimeLinesValidator;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistTimeLinesValidator.class)
public @interface ExistTimeLines {
    String message();

    boolean isFavorite() default false;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
