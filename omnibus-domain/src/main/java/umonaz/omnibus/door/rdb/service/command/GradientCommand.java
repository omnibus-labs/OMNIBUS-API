package umonaz.omnibus.door.rdb.service.command;

import java.util.Collections;
import java.util.List;
import lombok.Builder;
import umonaz.omnibus.door.rdb.core.vo.decoration.Gradient;
import umonaz.omnibus.door.rdb.service.command.param.PositionParam;

@Builder
public record GradientCommand(

    PositionParam begin,

    PositionParam end,

    List<Double> stops,

    List<String> colors
) {

    public static GradientCommand initialize(){
        return GradientCommand.builder()
                              .begin(PositionParam.initialize())
                              .end(PositionParam.initialize())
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