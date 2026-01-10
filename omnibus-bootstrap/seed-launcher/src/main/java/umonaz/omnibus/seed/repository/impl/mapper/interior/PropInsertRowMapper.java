package umonaz.omnibus.seed.repository.impl.mapper.interior;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

/**
 *  InteriorInsertQuery 기준으로 생성
 */
@RequiredArgsConstructor
@Builder
@Getter
public final class PropInsertRowMapper implements AbstractInsertRowMapper{

    private final byte[] id;

    private final String name;

    private final byte[] imageId;

    private final Boolean isPaid;

    private final Integer price;

    private final byte[] variantId;

    private final Double width;

    private final Double propDx;

    private final Double propDy;

    private final Double propAspectRatio;

    private final String propUiProperties;

    private final Integer layerOrder;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static PropInsertRowMapper convert( final byte[] variantId, ObjectMapper objecMapper , final Prop source ) throws JsonProcessingException{
        return PropInsertRowMapper.builder()
                                  .id( UuidToBytesConverter.generate( UUID.randomUUID() ) )
                                  .name( source.getName() )
                                  .imageId( UuidToBytesConverter.generate( source.getImage().getId() ) )
                                  .isPaid( source.getIsPaid() )
                                  .price( source.getPrice() )
                                  .variantId( variantId )
                                  .propDx( source.getPosition().getDx() )
                                  .width( source.getWidth() )
                                  .propDy( source.getPosition().getDy() )
                                  .propAspectRatio( source.getAspectRatio() )
                                  .propUiProperties( objecMapper.writeValueAsString(source.getUiProperties()) )
                                  .layerOrder( source.getLayerOrder() )
                                  .createdAt( Timestamp.from( Instant.now() ) )
                                  .updatedAt( Timestamp.from( Instant.now() ) )
                                  .build();
    }
}
