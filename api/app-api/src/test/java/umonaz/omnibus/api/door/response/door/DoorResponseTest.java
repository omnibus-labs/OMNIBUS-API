package umonaz.omnibus.api.door.response.door;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("DoorResponse")
class DoorResponseTest {

    private static final Map<String, Object> HANDLE_LAYOUT =
            Map.of("position", Map.of("dx", 0.78, "dy", 0.42), "size", Map.of("width", 0.12));

    @Nested
    @DisplayName("ofUniverse — Universe 목록용")
    class OfUniverse {

        @Test
        @DisplayName("currentHandle에서 layout을 제외한다")
        void ofUniverse_currentHandle_layout_제외() {
            UUID handleId = UUID.randomUUID();
            Door door = door_생성(handleId, "http://handle.png");

            DoorResponse result = DoorResponse.ofUniverse(door);

            assertThat(result.getCurrentHandle().getId()).isEqualTo(handleId.toString());
            assertThat(result.getCurrentHandle().getImageUrl()).isEqualTo("http://handle.png");
            assertThat(result.getCurrentHandle().getSettings()).isEmpty();
        }

        @Test
        @DisplayName("currentHandle을 제외한 나머지 필드는 of()와 동일하다")
        void ofUniverse_나머지_필드는_of와_동일() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            DoorResponse universe = DoorResponse.ofUniverse(door);
            DoorResponse full = DoorResponse.of(door);

            assertThat(universe.getDoorId()).isEqualTo(full.getDoorId());
            assertThat(universe.getUserId()).isEqualTo(full.getUserId());
            assertThat(universe.getUserName()).isEqualTo(full.getUserName());
            assertThat(universe.getUserCode()).isEqualTo(full.getUserCode());
            assertThat(universe.getIsInyeon()).isEqualTo(full.getIsInyeon());
            assertThat(universe.getEraserCount()).isEqualTo(full.getEraserCount());
            assertThat(universe.getCurrentPaint()).isEqualTo(full.getCurrentPaint());
            assertThat(universe.getCurrentSigns()).isEqualTo(full.getCurrentSigns());
        }

        @Test
        @DisplayName("currentDoorDecoration이 없으면 currentHandle은 null이다")
        void ofUniverse_decoration_없으면_currentHandle_null() {
            Door door = door_생성_without_decoration();

            DoorResponse result = DoorResponse.ofUniverse(door);

            assertThat(result.getCurrentHandle()).isNull();
            assertThat(result.getCurrentSigns()).isEmpty();
        }
    }

    @Nested
    @DisplayName("of — 기존 full 변환 (회귀 방지)")
    class Of {

        @Test
        @DisplayName("currentHandle에 layout을 그대로 유지한다")
        void of_currentHandle_layout_유지() {
            Door door = door_생성(UUID.randomUUID(), "http://handle.png");

            DoorResponse result = DoorResponse.of(door);

            assertThat(result.getCurrentHandle().getSettings()).containsAllEntriesOf(HANDLE_LAYOUT);
        }
    }

    @Nested
    @DisplayName("ofMy — 내 도어")
    class OfMy {

        @Test
        @DisplayName("프로필 이미지 URL을 내려준다")
        void ofMy_프로필_이미지_URL_매핑() {
            Door door = door_기본();
            Asset profile = mock(Asset.class);
            when(profile.getFullURI()).thenReturn("https://cdn.example.com/api/asset/abc123");
            when(door.getUser().getImage()).thenReturn(profile);

            DoorResponse result = DoorResponse.ofMy(door);

            assertThat(result.getProfileImageUrl()).isEqualTo("https://cdn.example.com/api/asset/abc123");
        }

        @Test
        @DisplayName("프로필 이미지가 없으면 null이다")
        void ofMy_프로필_이미지_없으면_null() {
            Door door = door_기본();

            DoorResponse result = DoorResponse.ofMy(door);

            assertThat(result.getProfileImageUrl()).isNull();
        }

        @Test
        @DisplayName("GET /api/users/me 와 같은 값을 내려준다")
        void ofMy_프로필_API와_동일한_값() {
            Door door = door_기본();
            Asset profile = mock(Asset.class);
            when(profile.getFullURI()).thenReturn("https://cdn.example.com/api/asset/abc123");
            when(door.getUser().getImage()).thenReturn(profile);

            assertThat(DoorResponse.ofMy(door).getProfileImageUrl())
                    .isEqualTo(door.getUser().getImage().getFullURI());
        }
    }

    private Door door_생성(UUID handleId, String imageUrl) {
        Asset image = mock(Asset.class);
        when(image.getFullURI()).thenReturn(imageUrl);

        Handle handle = mock(Handle.class);
        when(handle.getId()).thenReturn(handleId);
        when(handle.getImage()).thenReturn(image);

        CurrentDoorDecoration decoration = mock(CurrentDoorDecoration.class);
        when(decoration.getHandle()).thenReturn(handle);
        when(decoration.getCurrentHandleSettings())
                .thenReturn(
                        CurrentHandleSetting.builder().settings(HANDLE_LAYOUT).build());

        Door door = door_기본();
        when(door.getCurrentDoorDecoration()).thenReturn(decoration);
        return door;
    }

    private Door door_생성_without_decoration() {
        Door door = door_기본();
        when(door.getCurrentDoorDecoration()).thenReturn(null);
        return door;
    }

    private Door door_기본() {
        Users user = mock(Users.class);
        when(user.getId()).thenReturn(UUID.randomUUID());
        when(user.getName()).thenReturn("홍길동");
        when(user.getUserCode()).thenReturn("ABC123");

        Door door = mock(Door.class);
        when(door.getId()).thenReturn(UUID.randomUUID());
        when(door.getUser()).thenReturn(user);
        when(door.getIsInyeon()).thenReturn(true);
        when(door.getEraserCount()).thenReturn(3);
        return door;
    }
}
