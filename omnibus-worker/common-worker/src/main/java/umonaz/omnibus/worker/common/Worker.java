package umonaz.omnibus.worker.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Service;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Service
/**
 *  이 어노테이션이 붙은 클래스는 이벤트 워커임을 나타낸다.
 */
@Primary
@Documented
public @interface Worker {

    @AliasFor(annotation = Service.class)
    String value() default "";
}
