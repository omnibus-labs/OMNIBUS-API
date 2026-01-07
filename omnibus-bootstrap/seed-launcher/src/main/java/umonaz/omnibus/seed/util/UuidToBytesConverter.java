package umonaz.omnibus.seed.util;

import java.nio.ByteBuffer;
import java.util.UUID;

public final class UuidToBytesConverter {

    public static byte[] generate( final UUID uuid ){
        ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[16]);
        byteBuffer.putLong( uuid.getMostSignificantBits() );
        byteBuffer.putLong( uuid.getLeastSignificantBits() );
        return byteBuffer.array();
    }
}
