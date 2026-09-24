package umonaz.omnibus.room.rdb.command.param;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.interior.rdb.entity.Wall;

/**
 * 방에 저장하는 벽 설정이 고른 벽과 어긋나지 않는지 확인한다.
 *
 * <p>앱은 바닥 무늬 색을 벽 테마 인덱스로 정한다. 이 값이 wallId 와 어긋나면 같은 방을 주인과 방문자가 다른 색으로 본다.
 */
@DisplayName("CurrentWallParam")
class CurrentWallParamTest {

    private Wall wall(final Double themeIndex) {
        return Wall.builder()
                .id(UUID.randomUUID())
                .name("블루")
                .aspectRatio(0.8516)
                .uiProperties(themeIndex == null ? Map.of() : Map.of("themeIndex", themeIndex))
                .build();
    }

    @Test
    @DisplayName("카탈로그의 테마 인덱스를 정수로 싣는다")
    void carriesCatalogThemeIndex() {
        Map<String, Object> settings = CurrentWallParam.builder()
                .wallId("wall")
                .build()
                .toEntity(wall(2.0))
                .getSettings();

        assertThat(settings).containsEntry("themeIndex", 2).containsEntry("aspectRatio", 0.8516);
    }

    @Test
    @DisplayName("클라이언트가 보낸 테마 인덱스는 카탈로그 값으로 덮는다")
    void catalogOverridesClientThemeIndex() {
        Map<String, Object> settings = CurrentWallParam.builder()
                .wallId("wall")
                .settings(Map.of("themeIndex", 0))
                .build()
                .toEntity(wall(2.0))
                .getSettings();

        assertThat(settings).containsEntry("themeIndex", 2);
    }

    @Test
    @DisplayName("카탈로그가 쓰지 않는 키는 클라이언트가 보낸 대로 남긴다")
    void keepsClientOnlyKeys() {
        Map<String, Object> settings = CurrentWallParam.builder()
                .wallId("wall")
                .settings(Map.of("clientOnly", "keep"))
                .build()
                .toEntity(wall(1.0))
                .getSettings();

        assertThat(settings).containsEntry("clientOnly", "keep");
    }

    @Test
    @DisplayName("테마가 적히지 않은 벽은 0 으로 둔다")
    void fallsBackToBeige() {
        Map<String, Object> settings = CurrentWallParam.builder()
                .wallId("wall")
                .build()
                .toEntity(wall(null))
                .getSettings();

        assertThat(settings).containsEntry("themeIndex", 0);
    }
}
