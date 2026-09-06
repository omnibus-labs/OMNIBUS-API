package umonaz.omnibus.api.secrets.request.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;

/**
 * 내 방 기준 비밀 원형(Orb) 상대 좌표. 좌상단이 원점이고, <b>orb 의 좌상단 모서리</b>를 가리킨다.
 *
 * <p>좌표가 모서리라서 상한이 1.0 이 아니다. 1.0 이면 orb 몸통이 통째로 방 오른쪽(또는 아래) 바깥에
 * 놓인다. 방 밖으로 나간 orb 는 화면에 그려지지 않아 다시 잡아 끌 수 없고, 한 번 그렇게 저장되면
 * 좌표를 고칠 방법이 사라진다.
 *
 * <p>그래서 「방 안에 최소한 이만큼은 남는다」를 상한으로 삼는다({@link #MIN_VISIBLE_RATIO}).
 * orb 크기를 기준으로 잡지 않은 것은 서버가 그 크기를 모르기 때문이다. 크기를 넉넉히 가정해
 * {@code dx ≤ 1 − 크기} 로 조이면 「완전히 방 안에」가 보장되지만, 가정이 실제보다 크면 가장자리 근처의
 * 정상적인 드래그까지 400 으로 막는다. 정상 경로를 깨는 쪽이 더 나쁘다.
 *
 * <p>이 규칙은 orb 크기를 몰라도 성립한다. 남는 구간({@code 1 − dx})이 방 너비의
 * {@value #MIN_VISIBLE_RATIO} 이상이므로, orb 가 그보다 크기만 하면 그만큼은 반드시 방 위에 보인다.
 * orb 끼리 겹치거나 가장자리에 일부 걸치는 것은 그대로 허용한다 — 막으려는 것은 「완전히 사라지는 것」뿐이다.
 *
 * <p>값이 포스트잇({@code umonaz.omnibus.api.postit.request.PositionRequest})과 같지만 상수를 따로
 * 둔다. 문 위의 포스트잇과 방 안의 orb 는 크기도 배치도 다르고, 한쪽을 조정할 때 다른 쪽이 조용히
 * 따라 움직이면 안 된다.
 *
 * <p>dx/dy 는 수정(Patch)에서도 필수다. 위치를 아예 보내지 않는 것은 「이 필드는 건드리지 않는다」는
 * 뜻이라 허용하지만, 위치를 보내면서 한쪽 축만 담으면 나머지 축이 null 로 저장되어 좌표 자체가 깨진다.
 * 「보내지 않음」과 「반쪽만 보냄」은 다르게 다뤄야 한다.
 */
@Builder
public record PositionRequest(
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMin(
                        value = "0.0",
                        message = "0.0 이상이어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMax(
                        value = MAX_ANCHOR,
                        message = "비밀이 방 밖으로 벗어납니다. " + MAX_ANCHOR + " 이하여야 합니다.",
                        groups = {Create.class, Patch.class})
                Double dx,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMin(
                        value = "0.0",
                        message = "0.0 이상이어야 합니다.",
                        groups = {Create.class, Patch.class})
                @DecimalMax(
                        value = MAX_ANCHOR,
                        message = "비밀이 방 밖으로 벗어납니다. " + MAX_ANCHOR + " 이하여야 합니다.",
                        groups = {Create.class, Patch.class})
                Double dy) {

    /** orb 가 방 위에 남겨야 하는 최소 폭(방 크기 대비). 이만큼도 안 보이면 아무도 다시 잡을 수 없다. */
    public static final double MIN_VISIBLE_RATIO = 0.05;

    /**
     * 좌표 상한. {@code 1 − MIN_VISIBLE_RATIO} 다.
     *
     * <p>검증 애너테이션은 컴파일 시점 상수만 받으므로 계산식이 아니라 값을 적는다. {@link #MIN_VISIBLE_RATIO}
     * 를 바꾸면 이 값도 함께 고쳐야 한다.
     */
    public static final String MAX_ANCHOR = "0.95";

    public PositionParam toParam() {
        return PositionParam.builder().dx(dx).dy(dy).build();
    }
}
