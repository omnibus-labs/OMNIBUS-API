package doodle.fixture;

import static doodle.fixture.DoodleContentParamFixture.*;
import java.util.List;
import lombok.Getter;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import user.ids.UserIds;

@Getter
public enum DoodleCommandFixture {

    예시_낙서_1(
        DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            예시_낙서_내용1.getDoodleContentParam(),
                                                            예시_낙서_내용2.getDoodleContentParam(),
                                                            경로_누락.getDoodleContentParam()
                                                        )
                                                    )
                                                    .build()
                            )
                            .ownerUserId( UserIds.getRandomUser().getUserId().toString() )
                            .authorUserId( UserIds.getRandomUser().getUserId().toString() )
                            .build()
    ),
    사용자_일부_누락_1(
        DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            굵기_누락.getDoodleContentParam(),
                                                            색상_누락.getDoodleContentParam()
                                                        )
                                                    )
                                                    .build()
                            )
                            .ownerUserId( UserIds.getRandomUser().getUserId().toString() )
                            .authorUserId( null )
                            .build()
    ),
    사용자_누락(
       DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            예시_낙서_내용1.getDoodleContentParam(),
                                                            예시_낙서_내용2.getDoodleContentParam()
                                                        )
                                                    )
                                                    .build()
                            )
                            .build()
    ),
    내용_누락(
        DoodleCommand.builder()
                     .ownerUserId( UserIds.getRandomUser().getUserId().toString() )
                     .authorUserId( UserIds.getRandomUser().getUserId().toString() )
                     .build()
    );

    private final DoodleCommand doodleCommand;

    DoodleCommandFixture(final DoodleCommand doodleCommand) {
        this.doodleCommand = doodleCommand;
    }

    
}
