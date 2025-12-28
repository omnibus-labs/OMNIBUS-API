package umonaz.omnibus.event.annotation;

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
@Primary
@Documented
@Component
/**
 * 이 어노테이션이 붙은 클래스는 이벤트 발행기임을 나타낸다.
 */
public @interface Publisher {

    @AliasFor(annotation = Component.class)
    String value() default "";

}
