package doodle.fixture;

import static doodle.fixture.DoodleContentParamFixture.*;
import java.util.List;
import lombok.Getter;
import umonaz.omnibus.doodle.domain.command.DoodleCommand;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;
import user.fixtures.UserForDoodleFixtures;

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
                            .ownerUserId( UserForDoodleFixtures.낙서_대표_소유자.getUser().getId().toString() )
                            .authorUserId( UserForDoodleFixtures.낙서_대표_작성자.getUser().getId().toString() )
                            .build()
    ),
    예시_낙서_2(
        DoodleCommand.builder()
                            .doodleContentCommand(
                                DoodleContentCommand.builder()
                                                    .doodleLines(
                                                        List.of(
                                                            예시_낙서_내용1.getDoodleContentParam(),
                                                            예시_낙서_내용2.getDoodleContentParam(),
                                                            굵기_누락.getDoodleContentParam(),
                                                            색상_누락.getDoodleContentParam()
                                                        )
                                                    )
                                                    .build()
                            )
                            .ownerUserId( UserForDoodleFixtures.낙서_대표_소유자.getUser().getId().toString() )
                            .authorUserId( UserForDoodleFixtures.낙서_대표_작성자.getUser().getId().toString() )
                            .build()
    );

    private final DoodleCommand doodleCommand;

    DoodleCommandFixture(final DoodleCommand doodleCommand) {
        this.doodleCommand = doodleCommand;
    }

    
}
