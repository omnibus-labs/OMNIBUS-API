package umonaz.omnibus.postit.domain.model.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("PostIt — 역할 판정과 위치 이동")
class PostItRoleTest {

    private final UUID authorId = UUID.randomUUID();
    private final UUID ownerId = UUID.randomUUID();

    @Nested
    @DisplayName("isAuthoredBy")
    class IsAuthoredBy {

        @Test
        @DisplayName("작성자 본인이면 true")
        void 작성자() {
            assertThat(postIt().isAuthoredBy(authorId)).isTrue();
        }

        @Test
        @DisplayName("문 주인이면 false — 수정 경로에서 위치 전용 분기로 간다")
        void 문주인() {
            assertThat(postIt().isAuthoredBy(ownerId)).isFalse();
        }

        @Test
        @DisplayName("null 이 들어와도 깨지지 않는다")
        void null_안전() {
            assertThat(postIt().isAuthoredBy(null)).isFalse();
            assertThat(PostIt.builder().build().isAuthoredBy(authorId)).isFalse();
        }
    }

    @Nested
    @DisplayName("moveTo")
    class MoveTo {

        @Test
        @DisplayName("좌표만 바꾸고 다른 값은 그대로 둔다")
        void 좌표만_바꾼다() {
            PostIt postIt = postIt();

            postIt.moveTo(Position.builder().dx(0.42).dy(0.18).build());

            assertThat(postIt.getPosition().getDx()).isEqualTo(0.42);
            assertThat(postIt.getPosition().getDy()).isEqualTo(0.18);
            assertThat(postIt.getMessage()).isEqualTo("원본 내용");
            assertThat(postIt.getVisibleToPublic()).isTrue();
            assertThat(postIt.getAuthorUser().getId()).isEqualTo(authorId);
        }
    }

    private PostIt postIt() {
        Users owner = Users.builder().id(ownerId).build();
        Users author = Users.builder().id(authorId).build();

        return PostIt.builder()
                .id(UUID.randomUUID())
                .ownerDoor(Door.builder().id(UUID.randomUUID()).user(owner).build())
                .authorUser(author)
                .message("원본 내용")
                .visibleToPublic(true)
                .position(Position.builder().dx(0.1).dy(0.2).build())
                .build();
    }
}
