package umonaz.omnibus.seed.repository.impl.mapper.variant;

import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;

@Builder
public record HandleVariantInsertRowMapper(
    byte[] handleId,

    byte[] imageId,

    String slot,

    Timestamp createdAt,

    Timestamp updatedAt
) implements AbstractInsertRowMapper {

    public static List<HandleVariantInsertRowMapper> convert( final byte[] handleId ,final Collection<HandleVariant> source ) {
        return source.stream().
                     <HandleVariantInsertRowMapper> map( handleVariant -> HandleVariantInsertRowMapper.builder()
                                                                                               .handleId( handleId )
                                                                                               .imageId( convertBytes(handleVariant.getImage().getId()) )
                                                                                               .slot( handleVariant.getSlot() )
                                                                                                .createdAt( Timestamp.from( Instant.now() ) )
                                                                                                .updatedAt( Timestamp.from( Instant.now() ) )
                                                                                               .build() ).toList();
    }

    private static byte[] convertBytes( UUID uuid ){
        return  ByteBuffer.wrap(new byte[16])
                          .putLong(uuid.getMostSignificantBits())
                          .putLong(uuid.getLeastSignificantBits())
                          .array();
    }
}
