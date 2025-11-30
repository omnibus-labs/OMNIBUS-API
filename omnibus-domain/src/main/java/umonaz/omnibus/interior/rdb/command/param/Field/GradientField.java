package umonaz.omnibus.interior.rdb.command.param.Field;
import java.util.Collections;
import java.util.List;


import lombok.Builder;
import umonaz.omnibus.interior.rdb.core.vo.Gradient;

@Builder
public record GradientField(

    PositionField begin,

    PositionField end,

    List<Double> stops,

    List<String> colors
) {

    public static GradientField initialize(){
        return GradientField.builder()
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