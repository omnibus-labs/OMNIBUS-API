package door.fixture;

import java.util.UUID;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum DoorFixture {

    예시_문_1(
        Door.builder()
            .id( UUID.randomUUID() )
            .user(
                Users.builder()
                     .id( UUID.randomUUID() )
                     .name( "김철수" )
                     .userCode( "4A90E")
                     .build()
            )
            .isInyeon( true )
            .eraserCount( 1 )
            .build()
    ),

    예시_문_2(
        Door.builder()
            .id( UUID.randomUUID() )
            .user(
                Users.builder()
                     .id( UUID.randomUUID() )
                     .name( "아무개" )
                     .userCode( "6690E")
                     .build()
            ) 
            .isInyeon( false )
            .eraserCount( 0 )
            .build()
    );

    private final Door door;

}
