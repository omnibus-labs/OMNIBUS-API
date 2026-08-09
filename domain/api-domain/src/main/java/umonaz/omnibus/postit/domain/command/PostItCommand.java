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
