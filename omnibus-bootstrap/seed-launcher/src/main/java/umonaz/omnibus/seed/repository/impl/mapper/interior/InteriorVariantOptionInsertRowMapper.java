package umonaz.omnibus.seed.repository.impl.mapper.interior;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.seed.repository.impl.mapper.AbstractInsertRowMapper;
import umonaz.omnibus.seed.util.UuidToBytesConverter;
@RequiredArgsConstructor
@Builder
@Getter
public final class InteriorVariantOptionInsertRowMapper implements AbstractInsertRowMapper {
    
    private final byte[] imageId;

    private final byte[] variantId;

    private final String name;

    private final Boolean isPaid;

    private final Integer price;

    public static InteriorVariantOptionInsertRowMapper convert( byte[] variantId , Option option ) {
        return InteriorVariantOptionInsertRowMapper.builder()
                                                   .imageId( UuidToBytesConverter.generate( option.getImage().getId() ) )
                                                   .variantId( variantId )
                                                   .name( option.getName() )
                                                   .isPaid( option.getIsPaid() )
                                                   .price( option.getPrice() )
                                                   .build();
    }

}
