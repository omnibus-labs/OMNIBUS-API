package umonaz.omnibus.seed.common.constant.template;

import lombok.Getter;
import umonaz.omnibus.interior.rdb.core.vo.Gradient;
import umonaz.omnibus.interior.rdb.core.vo.Position;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Getter
public enum WallTemplate implements ResourceTemplate{

    WALL_0(
      ImageDescriptor.WALL_0,
            Wall.builder()
                    .id(UUID.randomUUID())
                    .name("string")
                    .isPaid(false)
                    .price(0)
                    .aspectRatio(0.0)
                    .uiProperties(new HashMap<>())
                    .gradient(
                            Gradient.builder()
                                    .begin(Position.builder()
                                            .dx(0.0)
                                            .dy(0.0)
                                            .build())
                                    .end(Position.builder()
                                            .dx(0.0)
                                            .dy(1.0)
                                            .build())
                                    .stops(List.of("0.0", "1.0"))
                                    .colors(List.of("#XXXXXX", "#XXXXXX"))
                                    .build()
                    )
                    .createdAt( Timestamp.from(Instant.now()) )
                    .updatedAt( Timestamp.from(Instant.now()) )
                    .build()
    );

    private final ImageDescriptor imageDescriptor;
    private final Wall wall;

    WallTemplate( final ImageDescriptor imageDescriptor, final Wall wall ) {
        this.imageDescriptor = imageDescriptor;
        this.wall = wall;
    }

    public static WallTemplate of(String key) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of( key );

        if( Objects.isNull( imageDescriptor ) ){
            return null;
        }

        return Stream.of( values() )
                     .filter( wallTemplate -> wallTemplate.getImageDescriptor().equals( imageDescriptor ) )
                     .findAny()
                     .orElse( null );
    }

}
