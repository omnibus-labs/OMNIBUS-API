package umonaz.omnibus.validator;

import jakarta.validation.Constraint;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = BoundedSettingsValidator.class)
public @interface BoundedSettings {

    String message() default "설정 값이 허용된 크기를 넘었습니다.";

    int maxNodes() default 64;

    int maxDepth() default 4;

    int maxStringLength() default 256;

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};
}
