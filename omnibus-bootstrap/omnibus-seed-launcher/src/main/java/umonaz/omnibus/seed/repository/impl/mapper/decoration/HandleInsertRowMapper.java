package umonaz.omnibus.seed.repository.impl.mapper.decoration;

import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;

/**
 *  DoorDecorationInsertQuery 기준으로 생성
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class HandleInsertRowMapper implements AbstractInsertRowMapper{
    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final Double handleDx;

    private final Double handleDy;

    private final String size;

    private final String uiProperties;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static HandleInsertRowMapper convert( final Handle source, final ObjectMapper objectMapper ) throws JsonProcessingException {
        return HandleInsertRowMapper.builder()
                                    .id( convertBytes(UUID.randomUUID()) )
                                    .name( source.getName() )
                                    .imageId( convertBytes( source.getImage().getId() ) )
                                    .isPaid( source.getIsPaid() )
                                    .price( source.getPrice() )
                                    .handleDx( source.getPosition().getDx() )
                                    .handleDy( source.getPosition().getDy() )
                                    .size( objectMapper.writeValueAsString(source.getSize()) )
                                    .uiProperties( objectMapper.writeValueAsString(source.getUiProperties()) )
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
