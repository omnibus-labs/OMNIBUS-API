package umonaz.omnibus.postit.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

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
import umonaz.omnibus.postit.port.out.PostItDeleter;
import umonaz.omnibus.postit.port.out.PostItLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeletePostItUseCase — 포스트잇 삭제")
class DeletePostItUseCaseTest {

    @Mock
    private PostItLoader postitLoader;

    @Mock
    private PostItDeleter postitDeleter;

    private DeletePostItUseCase deletePostItUseCase;

    private UUID postItId;
    private UUID requesterUserId;

    @BeforeEach
    void setUp() {
        deletePostItUseCase = new DeletePostItUseCase(postitLoader, postitDeleter);
        postItId = UUID.randomUUID();
        requesterUserId = UUID.randomUUID();
    }

    @Test
    @DisplayName("조회된 포스트잇을 그대로 삭제 포트에 넘긴다")
    void delete_passesLoadedPostItToDeleter() {
        PostIt postIt = postItWith(Status.ACTIVE);
        given(postitLoader.loadDeletableById(postItId, requesterUserId)).willReturn(postIt);

        deletePostItUseCase.delete(postItId, requesterUserId);

        then(postitDeleter).should().execute(postIt);
    }

    @Test
    @DisplayName("보관된 포스트잇도 같은 경로로 삭제한다")
    void delete_archivedPostIt_isDeletedToo() {
        // 보관함에서 고른 항목도 같은 DELETE 를 탄다. 상태로 거르면 보관함에서 지울 방법이 없어진다.
        PostIt postIt = postItWith(Status.ARCHIVED);
        given(postitLoader.loadDeletableById(postItId, requesterUserId)).willReturn(postIt);

        deletePostItUseCase.delete(postItId, requesterUserId);

        then(postitDeleter).should().execute(postIt);
    }

    @Test
    @DisplayName("권한이 없으면 조회 단계에서 미존재로 끝나고 삭제는 일어나지 않는다")
    void delete_withoutPermission_throwsNotFoundAndSkipsDelete() {
        // 로더가 문 주인·작성자 조건을 조회에 함께 걸므로, 제3자의 요청은 조회 단계에서 비어 돌아온다.
        given(postitLoader.loadDeletableById(postItId, requesterUserId))
                .willThrow(new PostItNotFoundException("해당 포스트잇은 없습니다."));

        assertThatThrownBy(() -> deletePostItUseCase.delete(postItId, requesterUserId))
                .isInstanceOf(PostItNotFoundException.class);

        then(postitDeleter).should(never()).execute(any());
    }

    private PostIt postItWith(final Status status) {
        return PostIt.builder().id(postItId).status(status).build();
    }
}
