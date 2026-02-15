package umonaz.omnibus.decoration.domain.command.param;

import java.util.Collections;
import java.util.List;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.field.PositionField;
import umonaz.omnibus.decoration.domain.model.vo.Gradient;

@Builder
public record GradientParam(

    PositionField begin,

    PositionField end,

    List<Double> stops,

    List<String> colors
) {

    public static GradientParam initialize(){
        return GradientParam.builder()
                              .begin(PositionField.initialize())
                              .end(PositionField.initialize())
                              .stops(Collections.emptyList())
                              .colors(Collections.emptyList())
                              .build();
    }

    public Gradient toEntity(){
        return Gradient.builder()
                       .begin(begin.toEntity())
                       .end(end.toEntity())
                       .stops(stops)
                       .colors(colors)
                       .build();
    }

} 