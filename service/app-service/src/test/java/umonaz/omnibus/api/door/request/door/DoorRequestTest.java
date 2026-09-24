package umonaz.omnibus.api.door.request.door;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.door.domain.command.DoorCommand;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;

/**
 * 문 꾸미기 저장 요청이 「표지판을 안 보냄」과 「표지판을 전부 뗌」을 가르는지 확인한다.
 *
 * <p>둘이 같은 값으로 접히던 시절에는 마지막 표지판 한 장을 떼고 저장해도 문에 그대로 남았다. 저장은 200 으로 끝나
 * 사용자에게는 삭제만 먹지 않는 것으로 보였다.
 */
@DisplayName("DoorRequest — PATCH /api/mydoor 요청 해석")
class DoorRequestTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private DoorCommand 요청을_읽는다(final String body) throws Exception {
        return objectMapper.readValue(body, DoorRequest.class).toCommand();
    }

    @Nested
    @DisplayName("표지판 목록")
    class Signs {

        @Test
        @DisplayName("빈 배열은 전부 떼라는 지시로 읽는다")
        void 빈_배열은_전체_삭제다() throws Exception {
            DoorCommand command = 요청을_읽는다("{\"currentSign\":[]}");

            assertThat(command.existsCurrentSignRequest()).isTrue();
            assertThat(command.currentSignParam()).isEmpty();
        }

        @Test
        @DisplayName("필드를 보내지 않으면 기존 표지판을 그대로 둔다")
        void 필드가_없으면_손대지_않는다() throws Exception {
            DoorCommand command = 요청을_읽는다("{\"currentPaint\":{\"paintId\":null}}");

            assertThat(command.existsCurrentSignRequest()).isFalse();
            assertThat(command.currentSignParam()).isNull();
        }

        @Test
        @DisplayName("보낸 순서를 그대로 둔다 — 문에 겹쳐 붙은 표지판의 순서가 저장할 때마다 달라지지 않는다")
        void 순서를_유지한다() throws Exception {
            String first = UUID.randomUUID().toString();
            String second = UUID.randomUUID().toString();
            String third = UUID.randomUUID().toString();

            DoorCommand command =
                    요청을_읽는다("{\"currentSign\":[{\"signId\":\"%s\"},{\"signId\":\"%s\"},{\"signId\":\"%s\"}]}"
                            .formatted(first, second, third));

            assertThat(command.currentSignParam())
                    .extracting(CurrentSignParam::signId)
                    .containsExactly(first, second, third);
        }

        @Test
        @DisplayName("같은 표지판을 두 번 보내도 한 장으로 본다")
        void 중복은_한_장이다() throws Exception {
            String signId = UUID.randomUUID().toString();

            DoorCommand command = 요청을_읽는다(
                    "{\"currentSign\":[{\"signId\":\"%s\",\"settings\":{\"dx\":0.1}},{\"signId\":\"%s\",\"settings\":{\"dx\":0.9}}]}"
                            .formatted(signId, signId));

            assertThat(command.currentSignParam()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("페인트·손잡이")
    class PaintAndHandle {

        @Test
        @DisplayName("보내지 않은 항목은 커맨드에서도 비어 있다")
        void 보내지_않은_항목은_비어_있다() throws Exception {
            DoorCommand command = 요청을_읽는다("{\"currentSign\":[]}");

            assertThat(command.existsCurrentPaint()).isFalse();
            assertThat(command.existsCurrentHandle()).isFalse();
        }
    }
}
