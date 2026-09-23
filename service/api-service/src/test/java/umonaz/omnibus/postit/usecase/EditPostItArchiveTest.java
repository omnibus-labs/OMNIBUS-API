package umonaz.omnibus.postit.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.postit.domain.model.constant.Status;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.PostItNotFoundException;
import umonaz.omnibus.postit.mapper.PostItMapper;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("EditPostItUseCase — 포스트잇 보관/보관 해제")
class EditPostItArchiveTest {

    @Mock
    private PostItLoader postitLoader;

    @Mock
    private PostItMapper postitMapper;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private OwnerOnlyEntitlementConsumer ownerOnlyEntitlementConsumer;

    private EditPostItUseCase editPostItUseCase;

    private UUID postItId;
    private UUID doorId;

    @BeforeEach
    void setUp() {
        editPostItUseCase = new EditPostItUseCase(
                postitLoader,
                postitMapper,
                new OwnerOnlyVisibilityValidator(relationLoader, ownerOnlyEntitlementConsumer, true));
        postItId = UUID.randomUUID();
        doorId = UUID.randomUUID();
    }

    @Test
    @DisplayName("보관된 포스트잇을 해제하면 ACTIVE 로 돌아온다")
    void unarchive_restoresActive() {
        PostIt postIt = postItWith(Status.ARCHIVED);
        given(postitLoader.loadByIdAndDoorId(postItId, doorId)).willReturn(postIt);

        editPostItUseCase.unarchive(postItId, doorId);

        assertThat(postIt.getStatus()).isEqualTo(Status.ACTIVE);
    }

    @Test
    @DisplayName("이미 활성인 포스트잇을 해제해도 ACTIVE 그대로 성공한다")
    void unarchive_alreadyActive_staysActive() {
        // 보관함에서 중복 탭이나 재시도가 그대로 들어온다. 여기서 예외를 던지면 클라이언트가 되돌릴 이유 없는 UI 를 롤백한다.
        PostIt postIt = postItWith(Status.ACTIVE);
        given(postitLoader.loadByIdAndDoorId(postItId, doorId)).willReturn(postIt);

        editPostItUseCase.unarchive(postItId, doorId);

        assertThat(postIt.getStatus()).isEqualTo(Status.ACTIVE);
    }

    @Test
    @DisplayName("내 문에 없는 포스트잇은 해제되지 않고 미존재로 끝난다")
    void unarchive_otherDoorPostIt_throwsNotFound() {
        // 로더가 문 ID 를 함께 걸어 조회하므로, 남의 문 포스트잇 ID 는 조회 단계에서 비어 돌아온다.
        given(postitLoader.loadByIdAndDoorId(postItId, doorId))
                .willThrow(new PostItNotFoundException("해당 포스트잇은 없습니다."));

        assertThatThrownBy(() -> editPostItUseCase.unarchive(postItId, doorId))
                .isInstanceOf(PostItNotFoundException.class);
    }

    @Test
    @DisplayName("보관은 ARCHIVED 로, 해제는 다시 ACTIVE 로 왕복한다")
    void archiveThenUnarchive_roundTrips() {
        PostIt postIt = postItWith(Status.ACTIVE);
        given(postitLoader.loadByIdAndDoorId(postItId, doorId)).willReturn(postIt);

        editPostItUseCase.archive(postItId, doorId);
        assertThat(postIt.getStatus()).isEqualTo(Status.ARCHIVED);

        editPostItUseCase.unarchive(postItId, doorId);
        assertThat(postIt.getStatus()).isEqualTo(Status.ACTIVE);
    }

    private PostIt postItWith(final Status status) {
        return PostIt.builder().id(postItId).status(status).build();
    }
}
