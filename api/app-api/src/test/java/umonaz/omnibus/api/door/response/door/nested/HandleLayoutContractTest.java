package umonaz.omnibus.api.door.response.door.nested;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;
import umonaz.omnibus.relation.domain.projection.current.RelationCurrentHandleResponse;

/**
 * 문 미리보기를 그리는 화면들이 같은 손잡이 좌표를 받는지 확인한다.
 *
 * <p>My Door·피드({@code CurrentHandleResponse})와 인연 그리드({@code RelationCurrentHandleResponse})는 응답 DTO 가 서로 다른
 * 모듈에 있다. 한쪽만 고치면 같은 문이 화면마다 다르게 그려지므로, 직렬화 결과가 같은지를 여기서 묶어 둔다.
 *
 * <p>클라이언트는 {@code top = height × position.dy}, {@code left = width × position.dx},
 * {@code handleWidth = width × size.width} 로 그린다. 키 이름이 곧 계약이다.
 */
@DisplayName("문 미리보기 손잡이 좌표 계약")
class HandleLayoutContractTest {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final UUID HANDLE_ID = UUID.randomUUID();

    private static final String IMAGE_URL = "https://cdn.example.com/api/asset/handle";

    /** 문 주인이 저장한 layout. 카탈로그 기본값(dx 0.1 / dy 0.508)과 다른 값이다. */
    private static final Map<String, Object> SAVED_LAYOUT =
            Map.of("position", Map.of("dx", 0.78, "dy", 0.42), "size", Map.of("width", 0.12));

    @Test
    @DisplayName("인연 그리드의 손잡이가 My Door·피드와 같은 JSON 으로 나간다")
    void 인연_그리드와_문_상세의_손잡이_직렬화가_같다() throws Exception {
        JsonNode myDoor = objectMapper.readTree(
                objectMapper.writeValueAsString(CurrentHandleResponse.of(handle(), savedSetting())));
        JsonNode friendships = objectMapper.readTree(
                objectMapper.writeValueAsString(new RelationCurrentHandleResponse(HANDLE_ID, IMAGE_URL, SAVED_LAYOUT)));

        assertThat(friendships).isEqualTo(myDoor);
    }

    @Test
    @DisplayName("좌표는 position.dx/dy 와 size.width 로 펼쳐진다")
    void 좌표_키가_계약대로_펼쳐진다() throws Exception {
        JsonNode handle = objectMapper.readTree(
                objectMapper.writeValueAsString(CurrentHandleResponse.of(handle(), savedSetting())));

        assertThat(handle.fieldNames()).toIterable().containsExactlyInAnyOrder("id", "imageUrl", "position", "size");
        assertThat(handle.path("position").path("dx").asDouble()).isEqualTo(0.78);
        assertThat(handle.path("position").path("dy").asDouble()).isEqualTo(0.42);
        assertThat(handle.path("size").path("width").asDouble()).isEqualTo(0.12);
    }

    private CurrentHandleSetting savedSetting() {
        return CurrentHandleSetting.builder().settings(SAVED_LAYOUT).build();
    }

    private Handle handle() {
        Asset image = mock(Asset.class);
        when(image.getFullURI()).thenReturn(IMAGE_URL);

        Handle handle = mock(Handle.class);
        when(handle.getId()).thenReturn(HANDLE_ID);
        when(handle.getImage()).thenReturn(image);
        return handle;
    }
}
