package umonaz.omnibus.postit.domain.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;

@DisplayName("PostItCommand — 요청에 담긴 필드 범위 판정")
class PostItCommandFieldScopeTest {

    @Nested
    @DisplayName("hasPosition")
    class HasPosition {

        @Test
        @DisplayName("위치가 담겨 있으면 true")
        void 위치있음() {
            assertThat(command().positionParam(position()).build().hasPosition())
                    .isTrue();
        }

        @Test
        @DisplayName("위치가 없으면 false — 수정에서 생략은 「건드리지 않는다」는 뜻이다")
        void 위치없음() {
            assertThat(command().build().hasPosition()).isFalse();
            assertThat(command().message("내용").build().hasPosition()).isFalse();
        }
    }

    @Nested
    @DisplayName("hasFieldsOtherThanPosition")
    class HasFieldsOtherThanPosition {

        @Test
        @DisplayName("위치만 담겨 있으면 false — 문 주인 요청이 통과하는 형태다")
        void 위치만() {
            assertThat(command().positionParam(position()).build().hasFieldsOtherThanPosition())
                    .isFalse();
        }

        @Test
        @DisplayName("아무것도 담기지 않아도 false")
        void 빈요청() {
            assertThat(command().build().hasFieldsOtherThanPosition()).isFalse();
        }

        @Test
        @DisplayName("내용·색·공개 범위·가림 구간은 각각 true")
        void 위치외_필드들() {
            assertThat(command().message("내용").build().hasFieldsOtherThanPosition())
                    .isTrue();
            assertThat(command().color(Color.PINK).build().hasFieldsOtherThanPosition())
                    .isTrue();
            assertThat(command().visibleToPublic(false).build().hasFieldsOtherThanPosition())
                    .isTrue();
            assertThat(command().visibleToPublic(true).build().hasFieldsOtherThanPosition())
                    .isTrue();
            assertThat(command()
                            .hiddenRangeParams(List.of(
                                    HiddenRangeParam.builder().start(0).end(2).build()))
                            .build()
                            .hasFieldsOtherThanPosition())
                    .isTrue();
        }

        @Test
        @DisplayName("가림 구간을 아예 안 보내면(null) false — 위치만 보낸 문 주인 요청이 여기 걸리면 안 된다")
        void 가림구간_안보냄() {
            assertThat(command().hiddenRangeParams(null).build().hasFieldsOtherThanPosition())
                    .isFalse();
        }

        @Test
        @DisplayName("빈 목록은 true — 「가림을 전부 지워 달라」는 요청이고, 그것도 문 주인이 할 수 없는 일이다")
        void 빈_가림구간은_보낸_것() {
            assertThat(command().hiddenRangeParams(List.of()).build().hasFieldsOtherThanPosition())
                    .isTrue();
        }
    }

    private static PostItCommand.PostItCommandBuilder command() {
        return PostItCommand.builder();
    }

    private static PositionParam position() {
        return PositionParam.builder().dx(0.4).dy(0.2).build();
    }
}
