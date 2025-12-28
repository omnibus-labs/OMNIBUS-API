package umonaz.omnibus.seed.common.constant.template;


import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import lombok.Getter;
import umonaz.omnibus.interior.rdb.core.vo.Position;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;

@Getter
public enum PropTemplate implements ResourceTemplate {

    Address_Book( 
        ImageDescriptor.BOOK_0,
        Collections.emptyList(),
        Prop.builder()
            .name( "Address Book" )
            .width(0.0857)
            .aspectRatio(1.3792)
            .position( Position.builder().dx( 0.5 ).dy( 0.5 ).build() )
            .uiProperties( Map.of(
            "anchor", "center",
            "draggable", true,
          "rotatable", true,
          "scalable", false
            ) )
            .layerOrder(2)
            .isPaid( false )
            .price( 0 )
            .createdAt( Timestamp.from(Instant.now()) )
            .updatedAt( Timestamp.from(Instant.now()) )
            .build()
    ),

    DESK_CHAIR(
        ImageDescriptor.DESK_CHAIR_0,
        List.of(
            ImageDescriptor.DESK_CHAIR_0,
            ImageDescriptor.DESK_CHAIR_BEIGE,
            ImageDescriptor.DESK_CHAIR_BROWN
        ),
        Prop.builder()
            .name( "Desk & Chair" )
            .width(0.394)
            .aspectRatio(1.0548)
            .position( Position.builder().dx( 0.5 ).dy( 0.5 ).build() )
            .uiProperties( Map.of(
            "anchor", "center",
            "draggable", true,
          "rotatable", true,
          "scalable", false
            ) )
            .layerOrder(1)
            .isPaid( false )
            .price( 0 )
            .createdAt( Timestamp.from(Instant.now()) )
            .updatedAt( Timestamp.from(Instant.now()) )
            .build()
    ),

    BOOK_SHELF(
        ImageDescriptor.BOOK_SHELF_0,
        List.of(
            ImageDescriptor.BOOK_SHELF_0,
            ImageDescriptor.BOOK_SHELF_BEIGE,
            ImageDescriptor.BOOK_SHELF_BLACK,
            ImageDescriptor.BOOK_SHELF_WHITE
        ),
        Prop.builder()
            .name( "Book Shelf" )
            .width(0.2159)
            .aspectRatio(2.2087)
            .position( Position.builder().dx( 0.5 ).dy( 0.5 ).build() )
            .uiProperties( Map.of(
            "anchor", "center",
            "draggable", true,
          "rotatable", true,
          "scalable", false
            ) )
            .layerOrder(1)
            .isPaid( false )
            .price( 0 )
            .createdAt( Timestamp.from(Instant.now()) )
            .updatedAt( Timestamp.from(Instant.now()) )
            .build()
    ),

    RUG(
        ImageDescriptor.RUG_0,
        List.of(
            ImageDescriptor.RUG_0,
            ImageDescriptor.RUG_BROWN
        ),
        Prop.builder()
            .name( "Rug" )
            .width(0.5129)
            .aspectRatio(1.6542)
            .position( Position.builder().dx( 0.5 ).dy( 0.8 ).build() )
            .uiProperties( Map.of(
            "anchor", "center",
            "draggable", true,
          "rotatable", true,
          "scalable", false
            ) )
            .layerOrder(0)
            .isPaid( false )
            .price( 0 )
            .createdAt( Timestamp.from(Instant.now()) )
            .updatedAt( Timestamp.from(Instant.now()) )
            .build()
    ),

    FLOOR_LAMP(
        ImageDescriptor.FLOOR_LAMP_0,
        List.of(
            ImageDescriptor.FLOOR_LAMP_0,
            ImageDescriptor.FLOOR_LAMP_BEIGE,
            ImageDescriptor.FLOOR_LAMP_WHITE
        ),
        Prop.builder()
            .name( "Floor Lamp" )
            .width(0.1484)
            .aspectRatio(0.3633)
            .position( Position.builder().dx( 0.75 ).dy( 0.55 ).build() )
            .uiProperties( Map.of(
            "anchor", "center",
            "draggable", true,
          "rotatable", true,
          "scalable", false
            ) )
            .layerOrder(1)
            .isPaid( false )
            .price( 0 )
            .createdAt( Timestamp.from(Instant.now()) )
            .updatedAt( Timestamp.from(Instant.now()) )
            .build()
    ),

    WALL_CLOCK(
        ImageDescriptor.CLOCK_0,
        List.of(
            ImageDescriptor.CLOCK_0,
            ImageDescriptor.CLOCK_MINT
        ),
        Prop.builder()
            .name( "Wall Clock" )
            .width(0.0801)
            .aspectRatio(0.8)
            .position( Position.builder().dx( 0.86 ).dy( 0.18 ).build() )
            .uiProperties( Map.of(
            "anchor", "center",
            "draggable", true,
          "rotatable", true,
          "scalable", false
            ) )
            .layerOrder(2)
            .isPaid( false )
            .price( 0 )
            .createdAt( Timestamp.from(Instant.now()) )
            .updatedAt( Timestamp.from(Instant.now()) )
            .build()
    );

    private final ImageDescriptor imageDescriptor;
    private final List<ImageDescriptor> variantImageDescriptors;
    private final Prop prop;

    PropTemplate( final ImageDescriptor imageDescriptor, final List<ImageDescriptor> variantImageDescriptors , final Prop prop ) {
        this.imageDescriptor = imageDescriptor;
        this.variantImageDescriptors = variantImageDescriptors;
        this.prop = prop;
    }

    public static PropTemplate of(String key) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of( key );

        if( Objects.isNull( imageDescriptor ) ){
            return null;
        }
 
        return Stream.of( values() )
                     .filter( propTemplate -> propTemplate.getImageDescriptor().equals( imageDescriptor ) )
                     .findAny()
                     .orElse( null );
    }
}
