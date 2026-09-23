package umonaz.omnibus.api.room.request.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.global.annotation.ExistInterior;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.validator.BoundedSettings;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 방에 놓을 소품 한 개.
 *
 * <p>{@code settings} 는 앱이 그리는 데 필요한 값(위치 · 뒤집힘 · 고른 색)을 담는 자유 형식 맵이다. 서버는 뜻을 해석하지 않고 JSON 컬럼에
 * 넣었다가 조회에서 그대로 돌려준다. 그래서 형식은 강제하지 않고 크기만 막는다 — {@link BoundedSettings} 참고.
 */
@Builder
public record CurrentPropRequest(
        @ExistInterior(
                        message = "해당 ID가 존재하지 않습니다",
                        groups = {Create.class, Update.class, Patch.class})
                @ValidUUID(groups = {Create.class, Update.class, Patch.class})
                @NotNull(message = "소품 ID는 필수입니다", groups = Patch.class) String propId,
        @BoundedSettings(
                        message = "소품 설정 값이 허용된 크기를 넘었습니다",
                        groups = {Create.class, Update.class, Patch.class})
                Map<String, Object> settings) {

    public CurrentPropParam toParam() {
        return CurrentPropParam.builder().propId(propId).settings(settings).build();
    }
}
