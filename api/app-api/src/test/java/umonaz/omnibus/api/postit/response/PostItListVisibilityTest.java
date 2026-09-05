package umonaz.omnibus.api.postit.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * My Door 는 목록으로 그린다. 목록 응답이 공개 범위를 싣지 않으면 앱은 비공개로 남긴 포스트잇도
 * 「전체 공개」로 표시할 수밖에 없다.
 */
@DisplayName("포스트잇 목록 응답 — visibleToPublic")
class PostItListVisibilityTest {

    @Test
    @DisplayName("활성 포스트잇의 공개 범위를 그대로 내려준다")
    void active_공개_범위() {
        assertThat(ActivePostItResponse.of(postIt(false)).getVisibleToPublic()).isFalse();
        assertThat(ActivePostItResponse.of(postIt(true)).getVisibleToPublic()).isTrue();
    }

    @Test
    @DisplayName("보관된 포스트잇의 공개 범위도 그대로 내려준다")
    void archived_공개_범위() {
        assertThat(ArchivedPostItResponse.of(postIt(false)).getVisibleToPublic())
                .isFalse();
        assertThat(ArchivedPostItResponse.of(postIt(true)).getVisibleToPublic()).isTrue();
    }

    private PostIt postIt(final boolean visibleToPublic) {
        return PostIt.builder()
                .id(UUID.randomUUID())
                .ownerDoor(Door.builder().id(UUID.randomUUID()).build())
                .authorUser(Users.builder().id(UUID.randomUUID()).name("작성자").build())
                .message("안녕하세요!")
                .color(Color.PINK)
                .visibleToPublic(visibleToPublic)
                .position(Position.builder().dx(0.3).dy(0.5).build())
                .hiddenRanges(List.of())
                .build();
    }
}
