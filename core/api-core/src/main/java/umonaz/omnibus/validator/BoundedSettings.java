package umonaz.omnibus.validator;

import jakarta.validation.Constraint;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 앱이 그대로 돌려받는 자유 형식 설정 맵의 크기를 제한한다.
 *
 * <p>방 꾸미기 저장({@code PATCH /api/myRoom})의 소품 설정처럼, 서버가 뜻을 해석하지 않고 JSON 컬럼에 넣었다가 조회에서 그대로 내보내는 값이
 * 대상이다. 서버가 읽지 않으므로 형식을 강제할 수는 없지만, 크기까지 맡겨 둘 이유는 없다.
 *
 * <p>제한이 없으면 가입한 사용자 누구나 자기 방 하나로 저장소와 응답 크기를 원하는 만큼 부풀릴 수 있다. 그 방은 방문자에게도 그대로 내려가므로 비용을 무는
 * 쪽이 자기 자신만도 아니다.
 *
 * <p>기본값은 실제로 오가는 설정({@code name} · {@code selectedColorName} · {@code position{dx,dy}} ·
 * {@code isFlipped} · {@code colorIndex} — 노드 8개, 깊이 2)에 여유를 크게 둔 값이다. 앱이 키를 몇 개 더 늘려도 걸리지 않고, 스크립트가
 * 부풀리는 크기는 막는다.
 */
@Target({ElementType.PARAMETER, ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = BoundedSettingsValidator.class)
public @interface BoundedSettings {

    String message() default "설정 값이 허용된 크기를 넘었습니다.";

    /** 맵·배열·값을 통틀어 셀 수 있는 노드의 최대 개수. */
    int maxNodes() default 64;

    /** 중첩 깊이의 상한. 맨 바깥 맵이 1 이다. */
    int maxDepth() default 4;

    /** 키와 문자열 값 하나의 최대 길이. */
    int maxStringLength() default 256;

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};
}
