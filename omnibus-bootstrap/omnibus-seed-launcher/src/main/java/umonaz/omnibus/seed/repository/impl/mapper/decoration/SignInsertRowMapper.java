package umonaz.omnibus.seed.repository.impl.mapper.decoration;

import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.util.UUID;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;

/**
 *  DoorDecorationInsertQuery 기준으로 생성
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class SignInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final Double width;

    private final Double signDx;

    private final Double signDy;

    private final Double signAspectRatio;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static SignInsertRowMapper convert( final Sign sign ){
        return SignInsertRowMapper.builder()
                                  .id( convertBytes( UUID.randomUUID() ) )
                                  .name( sign.getName() )
                                  .imageId( convertBytes( sign.getImage().getId() ) )
                                  .isPaid( sign.getIsPaid() )
                                  .price( sign.getPrice() )
                                  .width( sign.getWidth() )
                                  .signDx( sign.getPosition().getDx() )
                                  .signDy( sign.getPosition().getDy() )
                                  .signAspectRatio( sign.getAspectRatio() )
                                  .createdAt( new Timestamp( System.currentTimeMillis() ) )
                                  .updatedAt( new Timestamp( System.currentTimeMillis() ) )
                                  .build();
    }

    private static byte[] convertBytes( UUID uuid ){
        return  ByteBuffer.wrap(new byte[16])
                          .putLong(uuid.getMostSignificantBits())
                          .putLong(uuid.getLeastSignificantBits())
                          .array();
    }
}
