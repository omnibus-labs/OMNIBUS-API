package umonaz.omnibus.door.domain.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;

@Builder
public record CurrentHandleParam(String handleId, Map<String, Object> settings) {

    /**
     * 문을 새로 만들 때 붙이는 손잡이. 시드 카탈로그의 「클래식 손잡이」다.
     *
     * <p>시드는 기본키를 이름에서 유도한다({@code UUID.nameUUIDFromBytes("door_decoration:클래식_손잡이")}). 몇 번을 다시
     * 돌려도 같은 값이라 여기 적어 둘 수 있고, 꾸미기 탭에서 맨 앞(sortOrder 0)에 놓이는 손잡이라 앱이 쓰던 fallback 과도 같다.
     *
     * <p>기본값을 비워 두면 저장을 한 번도 하지 않은 사용자의 문이 {@code currentHandle: null} 로 내려가, 화면마다 다른
     * fallback 을 그린다.
     */
    private static final String DEFAULT_HANDLE_ID = "6c70bd24-77dd-3381-b83e-319cbdceda46";

    public CurrentHandleParam {
        if (Objects.isNull(settings)) {
            settings = Collections.emptyMap();
        }
    }

    public static CurrentHandleParam toDefault() {
        return CurrentHandleParam.builder().handleId(DEFAULT_HANDLE_ID).build();
    }

    public CurrentHandleSetting toEntity(Handle handle) {
        return CurrentHandleSetting.builder().settings(createSettings(handle)).build();
    }

    private Map<String, Object> createSettings(Handle handle) {
        return new HashMap<>() {
            {
                put("position", Objects.isNull(handle.getPosition()) ? Collections.emptyMap() : handle.getPosition());

                put("size", Objects.isNull(handle.getSize()) ? Collections.emptyMap() : handle.getSize());

                putAll(settings);
            }
        };
    }
}
