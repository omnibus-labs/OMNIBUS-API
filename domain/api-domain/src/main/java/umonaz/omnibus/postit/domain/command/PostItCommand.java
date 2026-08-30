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
        if (Objects.isNull(hiddenRangeParams)) {
            hiddenRangeParams = Collections.emptyList();
        }
        // visibleToPublic 의 null 은 "요청에 없음"을 뜻하므로 그대로 둔다.
        // 수정 시 null 은 기존 값 유지로 해석되고(PostItMapper 의 NullValuePropertyMappingStrategy.IGNORE),
        // 생성 시 기본값(true)은 toEntity() 에서 적용한다.
    }

    /** 요청에 위치가 담겨 있는지. */
    public boolean hasPosition() {
        return Objects.nonNull(positionParam);
    }

    /**
     * 위치 말고 다른 값이 하나라도 담겨 있는지. 문 주인 요청이 위치만 담았는지 가리는 데 쓴다.
     *
     * <p>빈 가림 구간 목록은 「보내지 않음」으로 본다. 요청 DTO 가 생략된 hiddenRanges 를 빈 목록으로
     * 채우므로, 비어 있음을 「보냈다」로 세면 위치만 보낸 문 주인 요청이 전부 막힌다.
     */
    public boolean hasFieldsOtherThanPosition() {
        return Objects.nonNull(message)
                || Objects.nonNull(color)
                || Objects.nonNull(visibleToPublic)
                || !hiddenRangeParams.isEmpty();
    }

    public PostIt toEntity() {
        return PostIt.builder()
                .message(message)
                .color(color)
                .position(positionParam.toEntity())
                .hiddenRanges(hiddenRangeParams.stream()
                        .map(HiddenRangeParam::toEntity)
                        .toList())
                .visibleToPublic(Objects.requireNonNullElse(visibleToPublic, Boolean.TRUE))
                .build();
    }
}
