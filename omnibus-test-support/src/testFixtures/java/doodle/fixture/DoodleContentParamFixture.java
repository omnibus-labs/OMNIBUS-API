package doodle.fixture;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import umonaz.omnibus.doodle.domain.command.param.DoodleContentParam;

@Getter
public enum DoodleContentParamFixture {

    예시_낙서_내용1(
        DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 10.0, "dy", 10.0),
                                         Map.of("dx", 20.0, "dy", 20.0),
                                         Map.of("dx", 30.0, "dy", 10.0)
                                     )
                                 )
                                 .color("#4A90E2")
                                 .width(3.0)
                                 .build()
    ),
    예시_낙서_내용2(
        DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 105.0, "dy", 10.0),
                                         Map.of("dx", 202.0, "dy", 20.0),
                                         Map.of("dx", 30.0, "dy", 10.0)
                                     )
                                 )
                                 .color("#05418aff")
                                 .width(3.0)
                                 .build()
    ),
    내용_누락(
        DoodleContentParam.builder()
                                 .path( null )
                                 .color( null )
                                 .width( null )
                                 .build()
    ),
    경로_누락(
        DoodleContentParam.builder()
                                 .path( null )
                                 .color( "#000000" )
                                 .width( 2.0 )
                                 .build()
    ),
    색상_누락(
        DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 10.0, "dy", 10.0),
                                         Map.of("dx", 20.0, "dy", 20.0)
                                     )
                                 )
                                 .color( null )
                                 .width( 2.0 )
                                 .build()
    ),
    굵기_누락(
        DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 10.0, "dy", 10.0),
                                         Map.of("dx", 20.0, "dy", 20.0)
                                     )
                                 )
                                 .color( "#000000" )
                                 .width( null )
                                 .build()
    );

    private final DoodleContentParam doodleContentParam;

    DoodleContentParamFixture(DoodleContentParam doodleContentParam){
        this.doodleContentParam = doodleContentParam;
    }

}
