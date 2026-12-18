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

    public PostItCommand {}

    public boolean hasPosition() {
        return Objects.nonNull(positionParam);
    }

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
