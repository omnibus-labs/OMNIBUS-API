package umonaz.omnibus.seed.util;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * 시드가 만드는 행의 기본키를 이름에서 유도한다.
 *
 * <p>같은 이름이면 언제 몇 번을 돌려도 같은 UUID 가 나온다. 덕분에 시드를 다시 실행해도 기존 행과 기본키가 겹쳐 INSERT IGNORE 로 걸러지고, 새로 추가한 리소스만 들어간다.
 */
public final class SeedId {

    /** 테이블별로 이름 공간을 나눠, 같은 이름이 다른 테이블에서 같은 키가 되지 않게 한다. */
    public static final String ASSET = "asset";

    public static final String DOOR_DECORATION = "door_decoration";

    public static final String INTERIOR = "interior";

    public static final String INTERIOR_VARIANT = "interior_variant";

    public static final String AD_IMAGE = "ad_image";

    private SeedId() {}

    public static UUID of(final String table, final String name) {
        return UUID.nameUUIDFromBytes((table + ':' + name).getBytes(StandardCharsets.UTF_8));
    }
}
