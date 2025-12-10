package doodle.fixture;

import static doodle.fixture.DoodleContentParamFixture.*;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import user.ids.UserIds;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DoodleCommandFixture {

    public static DoodleCommand 예시_낙서_1(){
        return DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            예시_낙서_내용1(),
                                                            예시_낙서_내용2(),
                                                            경로_누락()
                                                        )
                                                    )
                                                    .build()
                            )
                            .ownerUserId( UserIds.getRandomUser().toString() )
                            .authorUserId( UserIds.getRandomUser().toString() )
                            .build();
    }

    public static DoodleCommand 사용자_일부_누락_1(){
        return DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            굵기_누락(),
                                                            색상_누락()
                                                        )
                                                    )
                                                    .build()
                            )
                            .ownerUserId( UserIds.getRandomUser().toString() )
                            .authorUserId( null )
                            .build();
    }

    public static DoodleCommand 사용자_누락(){
        return DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            예시_낙서_내용1(),
                                                            예시_낙서_내용2()
                                                        )
                                                    )
                                                    .build()
                            )
                            .build();
    }

    public static DoodleCommand 내용_누락(){
        return DoodleCommand.builder()
                            .ownerUserId( UserIds.getRandomUser().toString() )
                            .authorUserId( UserIds.getRandomUser().toString() )
                            .build();
    }
    
}
