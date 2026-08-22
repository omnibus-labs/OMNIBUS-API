package umonaz.omnibus.seed.util;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.UUID;

/** UUID 를 MySQL binary(16) 컬럼에 넣을 바이트 배열로 바꾼다. */
public final class UuidToBytesConverter {

    private UuidToBytesConverter() {}

    /** null 이 들어오면 null 을 준다. 변형(variant)이 없는 소품처럼 FK 가 비어 있는 경우가 있다. */
    public static byte[] generate(final UUID uuid) {
        if (Objects.isNull(uuid)) {
            return null;
        }

        return ByteBuffer.wrap(new byte[16])
                .putLong(uuid.getMostSignificantBits())
                .putLong(uuid.getLeastSignificantBits())
                .array();
    }
}
