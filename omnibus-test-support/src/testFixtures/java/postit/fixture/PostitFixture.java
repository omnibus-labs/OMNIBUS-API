package postit.fixture;

import java.util.List;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.Postit;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum PostitFixture {

    포스트잇_응답_예시_1(
        Postit.builder()
              .id(UUID.randomUUID())
              .ownerDoor(
                Door.builder()
                    .id( UUID.randomUUID() )
                    .user(
                        Users.builder()
                             .id( UUID.randomUUID() )
                             .name("아무개")
                             .build()
                    )
                    .build() 
              )
              .authorUser(
                Users.builder()
                     .id( UUID.randomUUID() )
                     .name("김철수")
                     .build()
              )
              .message("안녕하세요!")
              .color(Color.PINK)
              .hiddenRanges( 
                List.of(
                    HiddenRange.builder()
                               .start(0)
                               .end(3)
                               .build(),
                    HiddenRange.builder()
                               .start(10)
                               .end(15)
                               .build()
              ))
              .position(
                Position.builder()
                        .dx(0.3)
                        .dy(0.5)
                        .build() 
              )
              .build()
    );

    private final Postit postit;
    

}
