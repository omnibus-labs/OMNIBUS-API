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
        @DisplayName("빈 가림 구간 목록은 「보내지 않음」으로 본다")
        void 빈_가림구간은_보내지_않은_것() {
            // 요청 DTO 가 생략된 hiddenRanges 를 빈 목록으로 채운다.
            // 이것을 「보냈다」로 세면 위치만 보낸 문 주인 요청이 전부 막힌다.
            assertThat(command().hiddenRangeParams(List.of()).build().hasFieldsOtherThanPosition())
                    .isFalse();
            assertThat(command().hiddenRangeParams(null).build().hasFieldsOtherThanPosition())
                    .isFalse();
        }
    }

    private static PostItCommand.PostItCommandBuilder command() {
        return PostItCommand.builder();
    }

    private static PositionParam position() {
        return PositionParam.builder().dx(0.4).dy(0.2).build();
    }
}
