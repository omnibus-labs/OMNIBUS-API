package umonaz.omnibus.postit.domain.command;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

@Builder
public record PostItCommand(
        String message,
        Color color,
        PositionParam positionParam,
        List<HiddenRangeParam> hiddenRangeParams,
        Boolean visibleToPublic) {

    public PostItCommand {
        // hiddenRangeParams 와 visibleToPublic 의 null 은 "요청에 없음"을 뜻하므로 그대로 둔다.
        // 수정 시 null 은 기존 값 유지로 해석되고(PostItMapper 의 NullValuePropertyMappingStrategy.IGNORE),
        // 생성 시 기본값은 toEntity() 에서 적용한다.
        //
        // 빈 목록으로 채우지 않는 것이 중요하다. 채우면 「가리기를 안 보냈다」와 「가림을 전부 지워 달라」가
        // 같은 값이 되어, 내용만 고치는 요청이 가림 구간을 함께 지운다.
    }

    /** 요청에 위치가 담겨 있는지. */
    public boolean hasPosition() {
        return Objects.nonNull(positionParam);
    }

    /**
     * 위치 말고 다른 값이 하나라도 담겨 있는지. 문 주인 요청이 위치만 담았는지 가리는 데 쓴다.
     *
     * <p>가림 구간은 목록이 비어 있어도 「보냈다」로 센다. 빈 목록은 「전부 지워 달라」는 뜻이고, 그것도
     * 문 주인이 할 수 없는 일이기 때문이다. 아예 보내지 않으면 null 이라 여기 걸리지 않는다.
     */
    public boolean hasFieldsOtherThanPosition() {
        return Objects.nonNull(message)
                || Objects.nonNull(color)
                || Objects.nonNull(visibleToPublic)
                || Objects.nonNull(hiddenRangeParams);
    }

    public PostIt toEntity() {
        return PostIt.builder()
                .message(message)
                .color(color)
                .position(positionParam.toEntity())
                .hiddenRanges(
                        Objects.isNull(hiddenRangeParams)
                                ? Collections.emptyList()
                                : hiddenRangeParams.stream()
                                        .map(HiddenRangeParam::toEntity)
                                        .toList())
                .visibleToPublic(Objects.requireNonNullElse(visibleToPublic, Boolean.TRUE))
                .build();
    }
}
