package door.fixture;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;
import umonaz.omnibus.doodle.domain.model.vo.DoodleContent;
import umonaz.omnibus.doodle.domain.model.vo.Path;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@Getter
public class DoorFixture {

    public static final Door generateRandomDoor(){

        final Users ownerUser =  Users.builder()
                                      .id( UUID.randomUUID() )
                                      .name( "김철수" )
                                      .userCode( "4A90E")
                                      .build();

        final Users authorUser =  Users.builder()
                                      .id( UUID.randomUUID() )
                                      .name( "방철" )
                                      .userCode( "55A2K")
                                      .build();

        final Door ownerDoor = Door.builder()
                                   .id( UUID.randomUUID() )
                                   .user( ownerUser )
                                   .build();
        
        final Set<Postit> postits = Set.of( Postit.builder()
                                     .id( UUID.randomUUID() )
                                     .message( "첫 번째 포스트잇" )
                                     .ownerDoor( ownerDoor )
                                     .authorUser( authorUser )
                                     .position( Position.builder()
                                                        .dx( 0.5 )
                                                        .dy( 0.5 )
                                                        .build() )
                                     .build()
                                   );

        final Set<Doodles> doodles = Set.of( Doodles.builder()
                                             .id( UUID.randomUUID() )
                                             .ownerDoor(ownerDoor)
                                             .authorUser(authorUser)
                                             .doodleContents( 
                                                List.of(
                                                    DoodleContent.builder()
                                                                 .color("#FF0000")
                                                                 .width(3.0)
                                                                 .path( List.of( Path.builder().dx(0.1).dy(0.2).build() ))
                                                                 .build()
                                                )
                                             )
                                             .build() );       
                                             
        postits.forEach( p -> p.setCreatedAt( Timestamp.from( Instant.now() )));   
        doodles.forEach( d -> d.setCreatedAt( Timestamp.from( Instant.now() )));

        return Door.builder()
                   .id( UUID.randomUUID() )
                   .user( ownerUser )
                   .postits( postits )
                   .doodles( doodles)
                   .isInyeon( true )
                   .eraserCount( 1 )
                   .build();
    }
}
