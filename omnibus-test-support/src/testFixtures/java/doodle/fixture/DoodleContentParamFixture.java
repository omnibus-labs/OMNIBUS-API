package doodle.fixture;

import java.util.List;
import java.util.Map;

import umonaz.omnibus.doodle.domain.command.param.DoodleContentParam;

public class DoodleContentParamFixture {

    public static DoodleContentParam 예시_낙서_내용1(){
        return DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 10.0, "dy", 10.0),
                                         Map.of("dx", 20.0, "dy", 20.0),
                                         Map.of("dx", 30.0, "dy", 10.0)
                                     )
                                 )
                                 .color("#4A90E2")
                                 .width(3.0)
                                 .build();
    }
    
    public static DoodleContentParam 예시_낙서_내용2(){
        return DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 15.0, "dy", 15.0),
                                         Map.of("dx", 25.0, "dy", 25.0),
                                         Map.of("dx", 35.0, "dy", 15.0)
                                     )
                                 )
                                 .color("#FF7AA9")
                                 .width(5.0)
                                 .build();
    }

    public static DoodleContentParam 내용_누락(){
        return DoodleContentParam.builder()
                                 .path( null )
                                 .color( null )
                                 .width( null )
                                 .build();
    }

    public static DoodleContentParam 경로_누락(){
        return DoodleContentParam.builder()
                                 .path( null )
                                 .color( "#000000" )
                                 .width( 2.0 )
                                 .build();
    }

    public static DoodleContentParam 색상_누락(){
        return DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 10.0, "dy", 10.0),
                                         Map.of("dx", 20.0, "dy", 20.0)
                                     )
                                 )
                                 .color( null )
                                 .width( 2.0 )
                                 .build();
    }

    public static DoodleContentParam 굵기_누락(){
        return DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         Map.of("dx", 10.0, "dy", 10.0),
                                         Map.of("dx", 20.0, "dy", 20.0)
                                     )
                                 )
                                 .color( "#000000" )
                                 .width( null )
                                 .build();
    }
}
