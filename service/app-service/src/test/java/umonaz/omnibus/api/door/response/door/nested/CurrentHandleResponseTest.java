package umonaz.omnibus.api.door.response.door.nested;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;

@DisplayName("CurrentHandleResponse")
class CurrentHandleResponseTest {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Nested
    @DisplayName("of — 저장된 layout 변환")
    class Of {

        @Test
        @DisplayName("직렬화하면 settings의 키가 position/size로 펼쳐진다")
        void of_직렬화_시_settings_평탄화() throws Exception {
            Handle handle = handle_생성(UUID.randomUUID(), "http://handle.png");
            CurrentHandleSetting settings = CurrentHandleSetting.builder()
                    .settings(Map.of("position", Map.of("dx", 0.78, "dy", 0.42), "size", Map.of("width", 0.12)))
                    .build();

            String json = objectMapper.writeValueAsString(CurrentHandleResponse.of(handle, settings));

            assertThat(objectMapper.readTree(json).fieldNames())
                    .toIterable()
                    .containsExactlyInAnyOrder("id", "imageUrl", "position", "size");
        }

        @Test
        @DisplayName("handle이 null이면 null을 반환한다")
        void of_handle_null이면_null_반환() {
            assertThat(CurrentHandleResponse.of(
                            null, CurrentHandleSetting.builder().build()))
                    .isNull();
        }
    }

    private Handle handle_생성(UUID handleId, String imageUrl) {
        Asset image = mock(Asset.class);
        when(image.getFullURI()).thenReturn(imageUrl);

        Handle handle = mock(Handle.class);
        when(handle.getId()).thenReturn(handleId);
        when(handle.getImage()).thenReturn(image);
        return handle;
    }
}
