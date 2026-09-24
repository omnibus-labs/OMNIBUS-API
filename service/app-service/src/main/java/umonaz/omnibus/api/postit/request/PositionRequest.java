package umonaz.omnibus.api.postit.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.postit.domain.command.param.PositionParam;

/**
 * 문 영역 기준 상대 좌표. 좌상단이 원점이고, <b>포스트잇의 좌상단 모서리</b>를 가리킨다.
 *
 * <p>좌표가 모서리라서 상한이 1.0 이 아니다. 1.0 이면 포스트잇 몸통이 통째로 문 오른쪽(또는 아래) 바깥에
 * 놓인다. 위치는 문 주인만 옮길 수 있는데, 화면 밖으로 나간 포스트잇은 문 주인도 잡아서 끌 수 없어
 * 한 번 그렇게 저장되면 되돌릴 길이 없다.
 *
 * <p>그래서 「문 안에 최소한 이만큼은 남는다」를 상한으로 삼는다({@link #MIN_VISIBLE_RATIO}).
 * 포스트잇 크기를 기준으로 잡지 않은 것은 서버가 그 크기를 모르기 때문이다. 크기를 넉넉히 가정해
 * {@code dx ≤ 1 − 크기} 로 조이면 「완전히 문 안에」가 보장되지만, 가정이 실제보다 크면 가장자리 근처의
 * 정상적인 드래그까지 400 으로 막힌다. 정상 경로를 깨는 쪽이 더 나쁘다.
 *
 * <p>이 규칙은 포스트잇 크기를 몰라도 성립한다. 남는 구간({@code 1 − dx})이 문 너비의
 * {@value #MIN_VISIBLE_RATIO} 이상이므로, 포스트잇이 그보다 크기만 하면 그만큼은 반드시 문 위에 보인다.
 * 포스트잇끼리 겹치거나 가장자리에 일부 걸치는 것은 그대로 허용한다 — 막으려는 것은 「완전히 사라지는 것」뿐이다.
 */
@Builder
public record PositionRequest(
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                @DecimalMin(
                        value = "0.0",
                        message = "0.0 이상이어야 합니다.",
                        groups = {Create.class, Update.class, Patch.class})
                @DecimalMax(
                        value = MAX_ANCHOR,
                        message = "포스트잇이 문 밖으로 벗어납니다. " + MAX_ANCHOR + " 이하여야 합니다.",
                        groups = {Create.class, Update.class, Patch.class})
                Double dx,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                @DecimalMin(
                        value = "0.0",
                        message = "0.0 이상이어야 합니다.",
                        groups = {Create.class, Update.class, Patch.class})
                @DecimalMax(
                        value = MAX_ANCHOR,
                        message = "포스트잇이 문 밖으로 벗어납니다. " + MAX_ANCHOR + " 이하여야 합니다.",
                        groups = {Create.class, Update.class, Patch.class})
                Double dy) {

    /** 포스트잇이 문 위에 남겨야 하는 최소 폭(문 크기 대비). 이만큼도 안 보이면 아무도 다시 잡을 수 없다. */
    public static final double MIN_VISIBLE_RATIO = 0.05;

    /**
     * 좌표 상한. {@code 1 − MIN_VISIBLE_RATIO} 다.
     *
     * <p>검증 애너테이션은 컴파일 시점 상수만 받으므로 계산식이 아니라 값을 적는다. {@link #MIN_VISIBLE_RATIO}
     * 를 바꾸면 이 값도 함께 고쳐야 한다.
     */
    public static final String MAX_ANCHOR = "0.95";

    public PositionParam toField() {
        return PositionParam.builder().dx(dx).dy(dy).build();
    }
}
