package umonaz.omnibus.api.postit.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.postit.domain.command.param.PositionParam;

/**
 * 문 영역 기준 상대 좌표. 좌상단이 원점이고 0.0~1.0 안에 있어야 한다.
 *
 * <p>범위를 서버에서 막는 것은 벗어난 값이 저장되면 되돌릴 길이 없기 때문이다. 위치는 문 주인만 옮길 수
 * 있는데, 화면 밖으로 나간 포스트잇은 문 주인도 잡아서 끌 수 없다.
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
                        value = "1.0",
                        message = "1.0 이하여야 합니다.",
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
                        value = "1.0",
                        message = "1.0 이하여야 합니다.",
                        groups = {Create.class, Update.class, Patch.class})
                Double dy) {

    public PositionParam toField() {
        return PositionParam.builder().dx(dx).dy(dy).build();
    }
}
