package umonaz.omnibus.postit.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.port.out.PostItLoader;

/**
 * 조회 유스케이스가 공개 범위를 무시하는 경로로 새지 않고, 조회자 기준 로더를 쓰는지 확인한다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("포스트잇 조회 유스케이스 — 조회자 기준 로더 사용")
class GetPostItVisibilityWiringTest {

    @Mock
    private PostItLoader postitLoader;

    @InjectMocks
    private GetPostItUseCase getPostItUseCase;

    @InjectMocks
    private GetPostItByUserIdUseCase getPostItByUserIdUseCase;

    @Test
    @DisplayName("단건 조회는 조회자 id 와 함께 loadVisibleById 를 호출한다")
    void singleReadUsesViewerScopedLoader() {
        UUID postItId = UUID.randomUUID();
        UUID viewerId = UUID.randomUUID();
        PostIt expected = PostIt.builder().id(postItId).build();
        given(postitLoader.loadVisibleById(postItId, viewerId)).willReturn(expected);

        PostIt actual = getPostItUseCase.execute(postItId, viewerId);

        assertThat(actual).isSameAs(expected);
        verify(postitLoader).loadVisibleById(postItId, viewerId);
    }

    @Test
    @DisplayName("목록 조회는 조회자 id 와 함께 loadVisibleByDoorId 를 호출한다")
    void listReadUsesViewerScopedLoader() {
        UUID doorId = UUID.randomUUID();
        UUID viewerId = UUID.randomUUID();
        List<PostIt> expected = List.of(PostIt.builder().id(UUID.randomUUID()).build());
        given(postitLoader.loadVisibleByDoorId(doorId, viewerId)).willReturn(expected);

        List<PostIt> actual = getPostItByUserIdUseCase.execute(doorId, viewerId);

        assertThat(actual).isEqualTo(expected);
        verify(postitLoader).loadVisibleByDoorId(doorId, viewerId);
    }
}
