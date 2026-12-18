package umonaz.omnibus.seed.util;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.UUID;

public final class UuidToBytesConverter {

    private UuidToBytesConverter() {}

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
