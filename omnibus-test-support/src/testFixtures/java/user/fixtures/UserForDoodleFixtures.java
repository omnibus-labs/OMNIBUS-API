package user.fixtures;

import java.util.UUID;
import java.util.stream.Stream;

import lombok.Getter;
import umonaz.omnibus.users.rdb.entity.Users;
import user.utils.UsersProvider;

@Getter
public enum UserForDoodleFixtures {

    낙서_대표_작성자(
        UsersProvider.createDummyUser()
    ),

    낙서_대표_소유자(
        UsersProvider.createDummyUser()
    );

    private final Users user; 

    UserForDoodleFixtures(final Users user){
        this.user = user;
    }

    public static UserForDoodleFixtures of(final UUID id){
        return Stream.of(values())
                     .filter( user -> user.getUser().getId().equals(id) )
                     .findFirst()
                     .orElseThrow(() -> new IllegalArgumentException("해당 ID를 가진 UserForDoodleFixtures가 없습니다."));
    }
}
