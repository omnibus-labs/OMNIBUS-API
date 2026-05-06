package umonaz.omnibus.seed.common.constant.image;


import java.util.stream.Stream;

import lombok.Getter;

@Getter
public enum ImageDescriptor {

    //door 
    PAINT_GREEN( ImageGroup.PAINT ,"door_green.png" ),
    PAINT_PURPLE( ImageGroup.PAINT ,"door_purple.png" ),
    PAINT_WOOD( ImageGroup.PAINT ,"door_wood.png" ),

    //handle
    HANDLE_0( ImageGroup.HANDLE ,"handle_0.png" ),
    HANDLE_0_GREEN( ImageGroup.HANDLE_VARIANT ,"handle_0_green.png" ),
    HANDLE_0_PURPLE( ImageGroup.HANDLE_VARIANT ,"handle_0_purple.png" ),
    HANDLE_0_WOOD( ImageGroup.HANDLE_VARIANT ,"handle_0_wood.png" ),

    HANDLE_1( ImageGroup.HANDLE ,"handle_1.png" ),
    HANDLE_1_GREEN( ImageGroup.HANDLE_VARIANT ,"handle_1_green.png" ),
    HANDLE_1_PURPLE( ImageGroup.HANDLE_VARIANT ,"handle_1_purple.png"),
    HANDLE_1_WOOD( ImageGroup.HANDLE_VARIANT ,"handle_1_wood.png" ),

    HANDLE_2( ImageGroup.HANDLE ,"handle_2.png" ),
    HANDLE_2_GREEN( ImageGroup.HANDLE_VARIANT ,"handle_2_green.png" ),
    HANDLE_2_PURPLE( ImageGroup.HANDLE_VARIANT ,"handle_2_purple.png"),
    HANDLE_2_WOOD( ImageGroup.HANDLE_VARIANT ,"handle_2_wood.png" ),

    HANDLE_3( ImageGroup.HANDLE ,"handle_3.png" ),
    HANDLE_3_GREEN( ImageGroup.HANDLE_VARIANT ,"handle_3_green.png" ),
    HANDLE_3_PURPLE( ImageGroup.HANDLE_VARIANT ,"handle_3_purple.png"),
    HANDLE_3_WOOD( ImageGroup.HANDLE_VARIANT ,"handle_3_wood.png" ),

    //sign
    SIGN_0( ImageGroup.SIGN ,"sign_0.png" ),
    SIGN_1( ImageGroup.SIGN ,"sign_1.png" ),
    SIGN_2( ImageGroup.SIGN ,"sign_2.png" ),

    //room background
    ROOM_BACKGROUND_BLUE( ImageGroup.ROOM_BACKGROUND ,"room_background_blue.png" ),
    ROOM_BACKGROUND_ORANGE( ImageGroup.ROOM_BACKGROUND ,"room_background_orange.png" ),
    ROOM_BACKGROUND( ImageGroup.ROOM_BACKGROUND ,"room_background.png" ),

    //walls
    WALL_0( ImageGroup.WALL,  "wall_0.png" ),

    //floors
    FLOOR_0( ImageGroup.FLOOR, "floor_0.png" ),

    //room items
    BOOK_0( ImageGroup.PROP ,"book_0.png" ),

    BOOK_SHELF_0( ImageGroup.PROP ,"book_shelf_0.png" ),
    BOOK_SHELF_BEIGE( ImageGroup.PROP_VARIANT ,"book_shelf_beige.png" ),
    BOOK_SHELF_BROWN( ImageGroup.PROP_VARIANT ,"book_shelf_brown.png" ),
    BOOK_SHELF_WHITE( ImageGroup.PROP_VARIANT ,"book_shelf_white.png" ),

    CLOCK_0( ImageGroup.PROP ,"clock_0.png" ),
    CLOCK_MINT( ImageGroup.PROP ,"clock_mint.png" ),
    
    DESK_CHAIR_0( ImageGroup.PROP ,"desk_chair_0.png" ),
    DESK_CHAIR_BEIGE( ImageGroup.PROP_VARIANT ,"desk_chair_beige.png" ),
    DESK_CHAIR_BROWN( ImageGroup.PROP_VARIANT ,"desk_chair_brown.png" ),
    DESK_CHAIR_WHITE( ImageGroup.PROP_VARIANT ,"desk_chair_white.png" ),

    FLOOR_LAMP_0( ImageGroup.PROP ,"floor_lamp_0.png" ),
    FLOOR_LAMP_BEIGE( ImageGroup.PROP_VARIANT ,"floor_lamp_beige.png" ),
    FLOOR_LAMP_WHITE( ImageGroup.PROP_VARIANT ,"floor_lamp_white.png" ),

    LAMP_0( ImageGroup.PROP ,"lamp_0.png" ),
    RUG_0( ImageGroup.PROP ,"rug_0.png" ),
    RUG_BROWN( ImageGroup.PROP_VARIANT ,"rug_brown.png" );

    private final ImageGroup imageType;

    private final String fileName;

    ImageDescriptor( final ImageGroup imageType, final String fileName ){
        this.imageType = imageType;
        this.fileName = fileName;
    }

    public static ImageDescriptor of( String fileName ){
        return Stream.of( ImageDescriptor.values() )
                     .filter( type -> type.getFileName().equalsIgnoreCase( fileName ) )
                     .findFirst()
                     .orElse( null );
    }
}
