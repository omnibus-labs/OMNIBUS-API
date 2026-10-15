package umonaz.omnibus.door.domain.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.door.domain.command.param.CurrentHandleParam;
import umonaz.omnibus.door.domain.command.param.CurrentPaintParam;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;

@Builder
public record DoorCommand(
        @JsonProperty("currentPaint") CurrentPaintParam currentPaintParam,
        @JsonProperty("currentHandle") CurrentHandleParam currentHandleParam,
        @JsonDeserialize(as = LinkedHashSet.class) @JsonProperty("currentSign")
                Set<CurrentSignParam> currentSignParam) {

    public boolean existsCurrentHandle() {
        return Objects.nonNull(currentHandleParam) && Objects.nonNull(currentHandleParam.handleId());
    }

    public boolean existsCurrentPaint() {
        return Objects.nonNull(currentPaintParam) && Objects.nonNull(currentPaintParam.paintId());
    }

    /**
     * 요청이 표지판 목록을 실어 보냈는지 여부. 목록이 비어 있어도 「실어 보냈다」이다.
     *
     * <p>예전에는 signId 가 있는 항목이 하나도 없으면 false 였다. 그래서 표지판을 전부 떼고 저장한 요청
     * ({@code "currentSign": []})이 표지판을 아예 보내지 않은 부분 수정과 똑같이 취급되어, 저장은 200 으로
     * 끝나는데 문에는 떼어 낸 표지판이 그대로 남았다. 마지막 한 장을 뗄 때만 재현되어 「지워지지 않는 표지판」으로
     * 보고됐다.
     *
     * <p>PATCH 의 부분 수정은 필드를 보내지 않는 것으로 나타낸다. 빈 배열은 「이 목록을 비운다」는 분명한 지시라,
     * 두 가지를 여기서 가른다. {@code null} 인지만 본다.
     */
    public boolean existsCurrentSignRequest() {
        return Objects.nonNull(currentSignParam);
    }
}
