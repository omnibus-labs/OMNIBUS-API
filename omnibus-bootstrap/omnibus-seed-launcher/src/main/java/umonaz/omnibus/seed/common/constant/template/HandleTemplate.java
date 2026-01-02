package umonaz.omnibus.seed.common.constant.template;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import lombok.Getter;
import umonaz.omnibus.door.rdb.core.vo.decoration.Position;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.seed.common.constant.image.ImageDescriptor;
import static umonaz.omnibus.seed.common.constant.template.HandleVariantTemplate.*;
@Getter
public enum HandleTemplate implements ResourceTemplate {

    클래식_손잡이(
        ImageDescriptor.HANDLE_0,
        List.of( 클래식_손잡이_1_VARIANT,
                 클래식_손잡이_2_VARIANT,
                 클래식_손잡이_3_VARIANT ),
        Handle.builder()
              .name( "클래식 손잡이" )
              .position( 
                Position.builder()
                        .dx( 0.1 )
                        .dy( 0.508 )
                        .build() 
              )
              .size(
                Map.of("width",0.2187)
              )
              .uiProperties(
                Map.of( "bottomSheetPadding", 12.0 )
              )
              .isPaid( false )
              .price( 0 )
              .createdAt( Timestamp.from(Instant.now()) )
              .updatedAt( Timestamp.from(Instant.now()) )
              .build()
    ),

    모던바_손잡이(
        ImageDescriptor.HANDLE_1,
        List.of( 모던바_손잡이_1_VARIANT,
                 모던바_손잡이_2_VARIANT,
                 모던바_손잡이_3_VARIANT ),
        Handle.builder()
              .name( "모던바 손잡이" )
              .position( 
                Position.builder()
                        .dx( 0.1 )
                        .dy( 0.512 )
                        .build() 
              )
              .size(
                Map.of("width",0.1983)
              )
              .uiProperties(
                Map.of( "bottomSheetPadding", 8.0 )
              )
              .isPaid( false )
              .price( 0 )
              .createdAt( Timestamp.from(Instant.now()) )
              .updatedAt( Timestamp.from(Instant.now()) )
              .build()
    ),

    작은_손잡이(
        ImageDescriptor.HANDLE_2,
        List.of( 작은_손잡이_1_VARIANT,
                 작은_손잡이_2_VARIANT,
                 작은_손잡이_3_VARIANT ),
        Handle.builder()
              .name( "작은 손잡이" )
              .position( 
                Position.builder()
                        .dx( 0.51 )
                        .dy( 0.095 )
                        .build() 
              )
              .size(
                Map.of("width",0.0933)
              )
              .uiProperties(
                Map.of( "bottomSheetPadding", 20.0 )
              )
              .isPaid( false )
              .price( 0 )
              .createdAt( Timestamp.from(Instant.now()) )
              .updatedAt( Timestamp.from(Instant.now()) )
              .build()
    ),

    장식_손잡이(
        ImageDescriptor.HANDLE_3,
        List.of( 장식_손잡이_1_VARIANT,
                 장식_손잡이_2_VARIANT,
                 장식_손잡이_3_VARIANT ),
        Handle.builder()
              .name( "장식 손잡이" )
              .position( 
                Position.builder()
                        .dx( 0.428 )
                        .dy( 0.1 )
                        .build() 
              )
              .size(
                Map.of("width",0.2128 )
              )
              .uiProperties(
                Map.of( "bottomSheetPadding", 15.0 )
              )
              .isPaid( false )
              .price( 0 )
              .createdAt( Timestamp.from(Instant.now()) )
              .updatedAt( Timestamp.from(Instant.now()) )
              .build()
    );

    private final ImageDescriptor imageDescriptor;
    private final List<HandleVariantTemplate> variantsDescriptors;
    private final Handle handle;

    HandleTemplate( final ImageDescriptor imageDescriptor,
                    final List<HandleVariantTemplate> variantsDescriptors,
                    final Handle handle ) {
        this.variantsDescriptors = variantsDescriptors;
        this.imageDescriptor = imageDescriptor;
        this.handle = handle;
    }

    public static HandleTemplate of(String key) {
        ImageDescriptor imageDescriptor = ImageDescriptor.of( key );

        if( Objects.isNull( imageDescriptor ) ){
            return null;
        }

        return Stream.of( values() )
                     .filter( handleTemplate -> handleTemplate.getImageDescriptor().equals( imageDescriptor ) )
                     .findAny()
                     .orElse( null );
    }

}
