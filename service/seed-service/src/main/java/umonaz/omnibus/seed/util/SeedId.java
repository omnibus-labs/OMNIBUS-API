package umonaz.omnibus.seed.util;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class SeedId {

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
