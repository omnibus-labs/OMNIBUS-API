package umonaz.omnibus.validator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;


/**
 * UUID 형식의 문자열인지 검증하는 어노테이션(Valid UUID)
 * @ValidUUID : Valid UUID
 */
@Target({ElementType.PARAMETER, ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidUUIDValidator.class)
public @interface ValidUUID {

    String message() default "올바른 UUID 형식이 아닙니다.";

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};
}
