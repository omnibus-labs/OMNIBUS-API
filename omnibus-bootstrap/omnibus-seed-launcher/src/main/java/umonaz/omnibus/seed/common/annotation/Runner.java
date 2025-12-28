package umonaz.omnibus.seed.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Component
@Primary
@Documented
/**
 * 이 어노테이션이 붙은 클래스는 시드 실행기임을 나타낸다.
 */
public @interface Runner {

    @AliasFor(annotation = Component.class)
    String value() default "";
}
