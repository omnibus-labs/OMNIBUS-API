package umonaz.omnibus.seed.common.constant.template;

import lombok.Getter;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Getter
public enum FloorTemplate implements ResourceTemplate{

    FLOOR_0( ImageDescriptor.FLOOR_0,
            Floor.builder()
                    .id(UUID.randomUUID())
                    .name("베이지 체크")
                    .isPaid(false)
                    .price(0)
                    .pattern(Map.of(
                            "patternType", 0,
                            "themeIndex", 0
                    ))
                    .createdAt( Timestamp.from(Instant.now()) )
                    .updatedAt( Timestamp.from(Instant.now()) )
                    .build()
            );

    private final ImageDescriptor imageDescriptor;
    private final Floor floor;

    FloorTemplate( final ImageDescriptor imageDescriptor, final Floor floor ) {
        this.imageDescriptor = imageDescriptor;
        this.floor = floor;
    }

    public static FloorTemplate of(String key) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of( key );

        if( Objects.isNull( imageDescriptor ) ){
            return null;
        }

        return Stream.of( values() )
                .filter( floorTemplate -> floorTemplate.getImageDescriptor().equals( imageDescriptor ) )
                .findAny()
                .orElse( null );
    }

}
