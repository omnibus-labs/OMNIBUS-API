package umonaz.omnibus.api.interior.request.nested;

import java.util.List;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.Field.GradientField;

@Builder
public record GradientRequest(

    PositionRequest begin,

    PositionRequest end,

    List<Double> stops,

    List<String> colors
) {

    public GradientField toParam() {
        return GradientField.builder()
                            .begin(begin.toField())
                            .end(end.toField())
                            .stops(stops)
                            .colors(colors)
                            .build();
    }

} 