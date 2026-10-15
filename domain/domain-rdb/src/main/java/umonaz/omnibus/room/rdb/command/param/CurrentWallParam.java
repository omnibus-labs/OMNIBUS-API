package umonaz.omnibus.room.rdb.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.room.rdb.core.vo.CurrentWallSetting;

@Builder
public record CurrentWallParam(String wallId, Map<String, Object> settings) {

    /** 벽 테마 인덱스 키. 카탈로그의 {@code uiProperties} 와 방 설정이 같은 이름을 쓴다. */
    public static final String THEME_INDEX = "themeIndex";

    /** 테마를 적어 두지 않은 벽의 테마 인덱스. 앱이 카탈로그를 못 읽었을 때 쓰던 값과 같다. */
    public static final int DEFAULT_THEME_INDEX = 0;

    public CurrentWallParam {
        if (Objects.isNull(settings)) {
            settings = Collections.emptyMap();
        }
    }

    public CurrentWallSetting toEntity(Wall wall) {
        return CurrentWallSetting.builder().settings(createSettings(wall)).build();
    }

    /**
     * 카탈로그가 정한 값을 클라이언트가 보낸 값 위에 덮는다.
     *
     * <p>벽에는 사용자가 고르는 값이 없다. 화면비도 테마 인덱스도 고른 벽이 정하는 값이라, 클라이언트가 보낸 숫자를 그대로 남기면 wallId 와
     * 어긋난 설정이 저장된다. 주인 화면과 방문자 화면이 서로 다른 색으로 바닥 무늬를 그리던 문제가 여기서 나왔다. 소품(CurrentPropParam)
     * 은 위치·색이 사용자 선택이라 반대로 클라이언트 값이 이긴다.
     *
     * <p>테마 인덱스를 굳이 방 설정에 적어 두는 것은, 앱이 이 값 하나로 바닥 무늬 색을 정하기 때문이다. 예전에는 응답에 없어
     * {@code GET /interior} 카탈로그를 다시 받아 wallId 로 되짚어야 했고, 카탈로그를 못 받은 클라이언트는 전부 0(베이지)로 그렸다.
     */
    private Map<String, Object> createSettings(Wall wall) {
        return new HashMap<>() {
            {
                putAll(settings);

                put("aspectRatio", getOrNull(wall.getAspectRatio()));

                put(THEME_INDEX, themeIndexOf(wall));
            }
        };
    }

    /** 카탈로그는 테마 인덱스를 실수로 들고 있다. 앱이 배열 첨자로 쓰는 값이라 정수로 적는다. */
    private int themeIndexOf(final Wall wall) {
        final Double themeIndex = wall.getUiProperties().get(THEME_INDEX);
        return Objects.isNull(themeIndex) ? DEFAULT_THEME_INDEX : themeIndex.intValue();
    }

    private <T> T getOrNull(T obj) {
        return Objects.isNull(obj) ? null : obj;
    }
}
