package umonaz.omnibus.api.room.request;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

/**
 * 방 꾸미기 저장 요청이 「소품을 안 보냄」과 「소품을 전부 치움」을 가르는지 확인한다. 문 표지판과 같은 규칙이다.
 */
@DisplayName("RoomRequest — PATCH /api/myRoom 요청 해석")
class RoomRequestTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private RoomCommand 요청을_읽는다(final String body) throws Exception {
        return objectMapper.readValue(body, RoomRequest.class).toCommand();
    }

    @Test
    @DisplayName("빈 배열은 전부 치우라는 지시로 읽는다")
    void 빈_배열은_전체_삭제다() throws Exception {
        RoomCommand command = 요청을_읽는다("{\"caseProp\":[]}");

        assertThat(command.existsCurrentProps()).isTrue();
        assertThat(command.currentPropParams()).isEmpty();
    }

    @Test
    @DisplayName("필드를 보내지 않으면 기존 소품을 그대로 둔다")
    void 필드가_없으면_손대지_않는다() throws Exception {
        RoomCommand command = 요청을_읽는다("{\"visitPermission\":\"PRIVATE_ONLY\"}");

        assertThat(command.existsCurrentProps()).isFalse();
        assertThat(command.currentPropParams()).isNull();
        assertThat(command.visitPermission()).isEqualTo(VisitPermission.PRIVATE_ONLY);
    }

    @Test
    @DisplayName("소품만 비우는 요청이 벽·바닥을 건드리지 않는다")
    void 소품만_비운다() throws Exception {
        RoomCommand command = 요청을_읽는다("{\"caseProp\":[]}");

        assertThat(command.existsCurrentWall()).isFalse();
        assertThat(command.existsCurrentFloor()).isFalse();
    }
}
