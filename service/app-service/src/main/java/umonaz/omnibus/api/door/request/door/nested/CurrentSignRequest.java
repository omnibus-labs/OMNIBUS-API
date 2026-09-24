package umonaz.omnibus.api.door.request.door.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;
import umonaz.omnibus.global.annotation.ExistDoorDecoration;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentSignRequest(
        @ExistDoorDecoration(
                        message = "해당 ID가 존재하지 않습니다",
                        groups = {Create.class, Update.class, Patch.class})
                @ValidUUID(groups = {Create.class, Update.class, Patch.class})
                @NotNull(message = "표지판 ID는 필수입니다", groups = Patch.class) String signId,
        Map<String, Object> settings) {

    public CurrentSignParam toParam() {
        return CurrentSignParam.builder().signId(signId).settings(settings).build();
    }

    /**
     * 같은 표지판을 두 번 보낸 요청은 한 장으로 본다. 문에 붙는 표지판은 {@code (문, 표지판)} 이 유일해 두 벌이 될 수 없다.
     *
     * <p>{@code hashCode} 를 함께 재정의한다. 요청 목록은 {@code Set} 으로 받는데, 레코드가 만들어 준 기본
     * {@code hashCode} 는 {@code settings} 까지 섞어 계산한다. 그러면 같은 표지판이라도 좌표가 다르면 다른 버킷에 들어가
     * {@code equals} 가 불릴 일이 없어, 여기서 걸러 내려던 중복이 그대로 통과한다.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CurrentSignRequest currentSignRequest)) return false;
        return Objects.equals(currentSignRequest.signId, this.signId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(signId);
    }
}
