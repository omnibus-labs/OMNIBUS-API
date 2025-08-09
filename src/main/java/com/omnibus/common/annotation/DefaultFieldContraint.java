package com.omnibus.common.annotation;

import static com.omnibus.common.CrudGroup.*;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * NotBlank와 NotNull를 가지고 있는 메타데이터 어노테이션
 * <pre>
 * NotBlank(message = "값이 빈 값입니다.",
 *      groups = {
 *          Create.class,
 *          Update.class
 *      }
 *  )
 *  NotNull(message = "값이 포함되어야 합니다.",
 *      groups = {
 *          Create.class,
 *          Update.class
 *      }
 *  )
 *  </pre>
 * @author Omnibus-BE(LSH)
 * 
 */
@Target({ElementType.PARAMETER,ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
    @NotBlank(message = "값이 빈 값입니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
        }
    )

public @interface DefaultFieldContraint {

}
