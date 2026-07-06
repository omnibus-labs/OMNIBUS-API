package postit.fixture;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter
public enum PostItFixture {
    포스트잇_응답_예시_1(PostIt.builder()
            .id(UUID.randomUUID())
            .ownerDoor(Door.builder()
                    .id(UUID.randomUUID())
                    .user(Users.builder().id(UUID.randomUUID()).name("아무개").build())
                    .build())
            .authorUser(Users.builder().id(UUID.randomUUID()).name("김철수").build())
            .message("안녕하세요!")
            .color(Color.PINK)
            .hiddenRanges(List.of(
                    HiddenRange.builder().start(0).end(3).build(),
                    HiddenRange.builder().start(10).end(15).build()))
            .position(Position.builder().dx(0.3).dy(0.5).build())
            .build()),

    포스트잇_hiddenRanges_없음(PostIt.builder()
            .id(UUID.randomUUID())
            .ownerDoor(Door.builder()
                    .id(UUID.randomUUID())
                    .user(Users.builder().id(UUID.randomUUID()).name("문주인").build())
                    .build())
            .authorUser(Users.builder().id(UUID.randomUUID()).name("이영희").build())
            .message("반가워요!")
            .color(Color.YELLOW)
            .hiddenRanges(List.of())
            .position(Position.builder().dx(0.1).dy(0.9).build())
            .build()),

    포스트잇_보관됨(PostIt.builder()
            .id(UUID.randomUUID())
            .ownerDoor(Door.builder()
                    .id(UUID.randomUUID())
                    .user(Users.builder().id(UUID.randomUUID()).name("문주인2").build())
                    .build())
            .authorUser(Users.builder().id(UUID.randomUUID()).name("박민수").build())
            .message("잘 지내세요~")
            .color(Color.BLUE)
            .hiddenRanges(List.of())
            .position(Position.builder().dx(0.5).dy(0.5).build())
            .build());

    private final PostIt postIt;
}
