package doodle.fixture;

import java.util.List;
import lombok.Getter;
import umonaz.omnibus.doodle.domain.command.field.PathField;
import umonaz.omnibus.doodle.domain.command.param.DoodleContentParam;

@Getter
public enum DoodleContentParamFixture {

    예시_낙서_내용1(
        DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                        PathField.builder()
                                                 .dx(10.0)
                                                 .dy(10.0)
                                                 .build(),

                                        PathField.builder()
                                                    .dx(20.0)
                                                    .dy(20.0)
                                                    .build(),

                                        PathField.builder()
                                                 .dx(30.0)
                                                 .dy(10.0)
                                                 .build()           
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
                                         PathField.builder()
                                                 .dx(10.0)
                                                 .dy(10.0)
                                                 .build(),

                                        PathField.builder()
                                                    .dx(20.0)
                                                    .dy(20.0)
                                                    .build(),

                                        PathField.builder()
                                                 .dx(30.0)
                                                 .dy(10.0)
                                                 .build()   
                                     )
                                 )
                                 .color("#05418aff")
                                 .width(3.0)
                                 .build()
    ),
    색상_누락(
        DoodleContentParam.builder()
                                 .path(
                                     List.of(
                                         PathField.builder()
                                                 .dx(10.0)
                                                 .dy(10.0)
                                                 .build(),

                                        PathField.builder()
                                                    .dx(20.0)
                                                    .dy(20.0)
                                                    .build(),

                                        PathField.builder()
                                                 .dx(30.0)
                                                 .dy(10.0)
                                                 .build()   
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
                                         PathField.builder()
                                                 .dx(10.0)
                                                 .dy(10.0)
                                                 .build(),

                                        PathField.builder()
                                                    .dx(20.0)
                                                    .dy(20.0)
                                                    .build(),

                                        PathField.builder()
                                                 .dx(30.0)
                                                 .dy(10.0)
                                                 .build()   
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
