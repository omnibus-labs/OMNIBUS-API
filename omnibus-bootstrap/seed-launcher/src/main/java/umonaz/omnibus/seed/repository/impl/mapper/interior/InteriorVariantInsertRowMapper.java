package umonaz.omnibus.seed.repository.impl.mapper.interior;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;

@RequiredArgsConstructor
@Getter
@Builder
public final class InteriorVariantInsertRowMapper implements AbstractInsertRowMapper {

    private final byte[] id;

    private final String type;

    private final String defaultOptionName;

    private final Timestamp createdAt;

    private final Timestamp updatedAt;

    public static InteriorVariantInsertRowMapper convert( final InteriorVariant interiorVariant ) {
        return InteriorVariantInsertRowMapper.builder()
                                            .id( UuidToBytesConverter.generate( UUID.randomUUID() ) )
                                            .type( interiorVariant.getType() )
                                            .defaultOptionName( interiorVariant.getDefaultOptionName() )
                                            .createdAt( Timestamp.from( Instant.now() ) )
                                            .updatedAt( Timestamp.from( Instant.now() ) )
                                            .build();
    }

}
