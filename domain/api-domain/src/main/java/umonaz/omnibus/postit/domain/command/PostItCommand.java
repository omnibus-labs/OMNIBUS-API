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
        if (Objects.isNull(visibleToPublic)) {
            visibleToPublic = Boolean.TRUE;
        }
    }

    public PostIt toEntity() {
        return PostIt.builder()
                .message(message)
                .color(color)
                .position(positionParam.toEntity())
                .hiddenRanges(hiddenRangeParams.stream()
                        .map(HiddenRangeParam::toEntity)
                        .toList())
                .visibleToPublic(visibleToPublic)
                .build();
    }
}
