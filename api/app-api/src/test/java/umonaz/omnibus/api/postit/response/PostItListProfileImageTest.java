package umonaz.omnibus.api.postit.response;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("포스트잇 목록 응답 — senderUserProfileImageUrl")
class PostItListProfileImageTest {

    @Test
    @DisplayName("활성 포스트잇은 문 주인이 아니라 작성자의 프로필을 내려준다")
    void active_작성자_프로필() {
        PostIt postIt = postIt("https://cdn.example.com/api/asset/author", "https://cdn.example.com/api/asset/owner");

        ActivePostItResponse result = ActivePostItResponse.of(postIt);

        assertThat(result.getSenderUserProfileImageUrl()).isEqualTo("https://cdn.example.com/api/asset/author");
    }

    @Test
    @DisplayName("보관된 포스트잇도 작성자의 프로필을 내려준다")
    void archived_작성자_프로필() {
        PostIt postIt = postIt("https://cdn.example.com/api/asset/author", "https://cdn.example.com/api/asset/owner");

        ArchivedPostItResponse result = ArchivedPostItResponse.of(postIt);

        assertThat(result.getSenderUserProfileImageUrl()).isEqualTo("https://cdn.example.com/api/asset/author");
    }

    @Test
    @DisplayName("작성자가 프로필을 등록하지 않았으면 null 이다")
    void 작성자_프로필_없으면_null() {
        PostIt postIt = postIt(null, "https://cdn.example.com/api/asset/owner");

        assertThat(ActivePostItResponse.of(postIt).getSenderUserProfileImageUrl())
                .isNull();
        assertThat(ArchivedPostItResponse.of(postIt).getSenderUserProfileImageUrl())
                .isNull();
    }

    private PostIt postIt(final String authorImageUrl, final String ownerImageUrl) {
        // 중첩 stubbing 은 UnfinishedStubbingException 이 되므로 when() 밖에서 먼저 만든다.
        Users owner = user("문주인", ownerImageUrl);
        Users author = user("작성자", authorImageUrl);

        Door ownerDoor = mock(Door.class);
        when(ownerDoor.getId()).thenReturn(UUID.randomUUID());
        when(ownerDoor.getUser()).thenReturn(owner);

        return PostIt.builder()
                .id(UUID.randomUUID())
                .ownerDoor(ownerDoor)
                .authorUser(author)
                .message("안녕하세요!")
                .color(Color.PINK)
                .position(Position.builder().dx(0.3).dy(0.5).build())
                .hiddenRanges(List.of())
                .build();
    }

    private Users user(final String name, final String imageUrl) {
        Users user = mock(Users.class);
        when(user.getId()).thenReturn(UUID.randomUUID());
        when(user.getName()).thenReturn(name);

        if (imageUrl != null) {
            Asset image = mock(Asset.class);
            when(image.getFullURI()).thenReturn(imageUrl);
            when(user.getImage()).thenReturn(image);
        }

        return user;
    }
}
