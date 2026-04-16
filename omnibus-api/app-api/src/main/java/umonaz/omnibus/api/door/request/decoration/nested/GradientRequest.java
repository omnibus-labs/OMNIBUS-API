package umonaz.omnibus.api.door.request.decoration.nested;

import java.util.List;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.param.GradientParam;

@Builder
public record GradientRequest(

    PositionRequest begin,

    PositionRequest end,

    List<String> stops,

    List<String> colors
) {

    public GradientParam toCommand() {
        return GradientParam.builder()
                              .begin(begin.toField())
                              .end(end.toField())
                              .stops(stops)
                              .colors(colors)
                              .build();
    }
} 