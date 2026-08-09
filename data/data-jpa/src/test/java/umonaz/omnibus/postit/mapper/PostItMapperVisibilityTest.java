package umonaz.omnibus.postit.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.entity.PostIt;

/**
 * 수정 매핑이 공개 범위를 어떻게 다루는지 확인한다.
 *
 * <p>요청에 값이 없을 때(null) 기존 값을 덮어쓰면 「문 주인에게만 공개」 포스트잇이 조용히 공개로 바뀐다.
 * 실제 생성된 MapStruct 구현으로 검증한다.
 */
@DisplayName("PostItMapper — 수정 시 공개 범위 매핑")
class PostItMapperVisibilityTest {

    private final PostItMapper postItMapper = new PostItMapperImpl();

    @Test
    @DisplayName("요청에 visibleToPublic 이 없으면 기존 비공개 설정을 유지한다")
    void nullKeepsStoredValue() {
        PostIt stored = PostIt.builder().visibleToPublic(false).build();

        postItMapper.patchMap(stored, PostItCommand.builder().message("내용만 수정").build());

        assertThat(stored.getVisibleToPublic()).isFalse();
        assertThat(stored.getMessage()).isEqualTo("내용만 수정");
    }

    @Test
    @DisplayName("visibleToPublic=false 를 보내면 반영된다")
    void falseIsApplied() {
        PostIt stored = PostIt.builder().visibleToPublic(true).build();

        postItMapper.patchMap(
                stored, PostItCommand.builder().visibleToPublic(false).build());

        assertThat(stored.getVisibleToPublic()).isFalse();
    }

    @Test
    @DisplayName("visibleToPublic=true 를 보내면 반영된다")
    void trueIsApplied() {
        PostIt stored = PostIt.builder().visibleToPublic(false).build();

        postItMapper.patchMap(
                stored, PostItCommand.builder().visibleToPublic(true).build());

        assertThat(stored.getVisibleToPublic()).isTrue();
    }

    @Test
    @DisplayName("생성 시 visibleToPublic 을 생략하면 전체 공개(true)가 기본값이다")
    void createDefaultsToPublic() {
        PostIt created = PostItCommand.builder()
                .message("새 포스트잇")
                .positionParam(PositionParam.builder().dx(0.1).dy(0.2).build())
                .build()
                .toEntity();

        assertThat(created.getVisibleToPublic()).isTrue();
    }
}
