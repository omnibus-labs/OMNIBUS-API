package user.fixtures;

import java.util.UUID;
import java.util.stream.Stream;

import lombok.Getter;
import umonaz.omnibus.users.domain.model.entity.Users;
import user.utils.UsersProvider;

@Getter
public enum UserForDoodleFixtures {

    낙서_대표_작성자(
        UsersProvider.createDummyUser(),
        UUID.randomUUID()
    ),

    낙서_대표_소유자(
        UsersProvider.createDummyUser(),
        UUID.randomUUID()
    );

    private final Users user; 

    private final UUID id;

    UserForDoodleFixtures(final Users user, final UUID id){
        this.user = user;
        this.id = id;
    }

    public static UserForDoodleFixtures of(final UUID id){
        return Stream.of(values())
                     .filter( user -> user.getId().equals(id) )
                     .findFirst()
                     .orElseThrow(() -> new IllegalArgumentException("해당 ID를 가진 UserForDoodleFixtures가 없습니다."));
    }

    public Users getUserIncludingId(){
        return this.user.toBuilder()
                        .id( this.id )
                        .build();
    }
}
