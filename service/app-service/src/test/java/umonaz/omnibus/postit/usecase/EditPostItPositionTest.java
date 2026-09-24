package umonaz.omnibus.postit.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.postit.exception.PostItOwnerCanEditPositionOnlyException;
import umonaz.omnibus.postit.exception.PostItPositionEditForbiddenException;
import umonaz.omnibus.postit.mapper.PostItMapper;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 역할별로 고칠 수 있는 필드가 갈리는지 확인한다.
 *
 * <p>작성자는 위치를 못 옮기고, 문 주인은 위치만 옮긴다. 두 규칙이 서로를 막아 주지 않으면 남의 문에 붙인
 * 사람이 배치를 흐트러뜨리거나, 문 주인이 남의 말을 대신 고쳐 쓰게 된다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EditPostItUseCase — 역할별 수정 가능 필드")
class EditPostItPositionTest {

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
    private UUID authorId;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        editPostItUseCase = new EditPostItUseCase(
                postitLoader,
                postitMapper,
                new OwnerOnlyVisibilityValidator(relationLoader, ownerOnlyEntitlementConsumer, true));
        postItId = UUID.randomUUID();
        authorId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("문 주인 — 위치만 옮길 수 있다")
    class DoorOwner {

        @Test
        @DisplayName("위치만 보내면 좌표가 바뀐다")
        void 위치만_보내면_반영() {
            PostIt stored = storedPostIt();
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(stored);

            PostIt result = editPostItUseCase.patch(postItId, ownerId, positionCommand(0.42, 0.18));

            assertThat(result.getPosition().getDx()).isEqualTo(0.42);
            assertThat(result.getPosition().getDy()).isEqualTo(0.18);
        }

        @Test
        @DisplayName("일반 수정 경로를 타지 않는다 — 위치 말고 아무것도 건드리지 않게")
        void 일반수정경로를_타지_않는다() {
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(storedPostIt());

            editPostItUseCase.patch(postItId, ownerId, positionCommand(0.42, 0.18));

            verify(postitMapper, never()).patchMap(any(), any());
        }

        @Test
        @DisplayName("내용을 함께 보내면 postIt-007 로 막고 좌표도 바꾸지 않는다")
        void 내용을_함께보내면_거부() {
            PostIt stored = storedPostIt();
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(stored);

            PostItCommand command = PostItCommand.builder()
                    .positionParam(PositionParam.builder().dx(0.42).dy(0.18).build())
                    .message("남의 글 고치기")
                    .build();

            assertThatThrownBy(() -> editPostItUseCase.patch(postItId, ownerId, command))
                    .isInstanceOf(PostItOwnerCanEditPositionOnlyException.class);

            assertThat(stored.getPosition().getDx()).isEqualTo(0.1);
            verify(postitMapper, never()).patchMap(any(), any());
        }

        @Test
        @DisplayName("공개 범위를 바꾸려 하면 postIt-007 — 쓴 사람의 것이다")
        void 공개범위_변경_거부() {
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(storedPostIt());

            PostItCommand command =
                    PostItCommand.builder().visibleToPublic(false).build();

            assertThatThrownBy(() -> editPostItUseCase.patch(postItId, ownerId, command))
                    .isInstanceOf(PostItOwnerCanEditPositionOnlyException.class);
        }

        @Test
        @DisplayName("색을 바꾸려 하면 postIt-007")
        void 색_변경_거부() {
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(storedPostIt());

            PostItCommand command = PostItCommand.builder().color(Color.PINK).build();

            assertThatThrownBy(() -> editPostItUseCase.patch(postItId, ownerId, command))
                    .isInstanceOf(PostItOwnerCanEditPositionOnlyException.class);
        }

        @Test
        @DisplayName("가림 구간을 보내면 postIt-007")
        void 가림구간_거부() {
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(storedPostIt());

            PostItCommand command = PostItCommand.builder()
                    .hiddenRangeParams(
                            List.of(HiddenRangeParam.builder().start(0).end(2).build()))
                    .build();

            assertThatThrownBy(() -> editPostItUseCase.patch(postItId, ownerId, command))
                    .isInstanceOf(PostItOwnerCanEditPositionOnlyException.class);
        }

        @Test
        @DisplayName("빈 요청은 아무것도 바꾸지 않고 통과한다 — 빈 가림 구간을 「보냈다」로 세지 않는다")
        void 빈요청_통과() {
            PostIt stored = storedPostIt();
            given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(stored);

            PostIt result = editPostItUseCase.patch(
                    postItId, ownerId, PostItCommand.builder().build());

            assertThat(result.getPosition().getDx()).isEqualTo(0.1);
            verify(postitMapper, never()).patchMap(any(), any());
        }
    }

    @Nested
    @DisplayName("작성자 — 위치는 못 옮긴다")
    class Author {

        @Test
        @DisplayName("위치를 보내면 postIt-006 으로 막고 좌표도 바꾸지 않는다")
        void 위치_변경_거부() {
            PostIt stored = storedPostIt();
            given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

            PostItCommand command = positionCommand(0.42, 0.18);

            assertThatThrownBy(() -> editPostItUseCase.patch(postItId, authorId, command))
                    .isInstanceOf(PostItPositionEditForbiddenException.class);

            assertThat(stored.getPosition().getDx()).isEqualTo(0.1);
            verify(postitMapper, never()).patchMap(any(), any());
        }

        @Test
        @DisplayName("내용만 보내면 기존처럼 수정된다")
        void 내용_수정_허용() {
            PostIt stored = storedPostIt();
            given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

            PostItCommand command = PostItCommand.builder().message("고친 내용").build();

            editPostItUseCase.patch(postItId, authorId, command);

            verify(postitMapper).patchMap(stored, command);
        }

        @Test
        @DisplayName("본문 가림 구간도 고칠 수 있다 — 자기 글이다")
        void 가림구간_수정_허용() {
            PostIt stored = storedPostIt();
            given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

            PostItCommand command = PostItCommand.builder()
                    .hiddenRangeParams(
                            List.of(HiddenRangeParam.builder().start(0).end(3).build()))
                    .build();

            editPostItUseCase.patch(postItId, authorId, command);

            verify(postitMapper).patchMap(stored, command);
        }

        @Test
        @DisplayName("내용과 위치를 함께 보내도 막는다 — 위치가 섞여 있으면 통째로 거부")
        void 내용과_위치_함께_거부() {
            given(postitLoader.loadEditableById(postItId, authorId)).willReturn(storedPostIt());

            PostItCommand command = PostItCommand.builder()
                    .message("고친 내용")
                    .positionParam(PositionParam.builder().dx(0.42).dy(0.18).build())
                    .build();

            assertThatThrownBy(() -> editPostItUseCase.patch(postItId, authorId, command))
                    .isInstanceOf(PostItPositionEditForbiddenException.class);

            verify(postitMapper, never()).patchMap(any(), any());
        }
    }

    @Test
    @DisplayName("문 주인과 작성자를 가르는 기준은 작성자 여부다 — 조회가 이미 제3자를 걸러 냈다")
    void 역할판정은_작성자여부로() {
        PostIt stored = storedPostIt();
        given(postitLoader.loadEditableById(postItId, ownerId)).willReturn(stored);

        // 작성자가 아니면 문 주인 경로로 간다. 조회가 「문 주인이거나 작성자」만 돌려주기 때문이다.
        assertThat(stored.isAuthoredBy(ownerId)).isFalse();

        editPostItUseCase.patch(postItId, ownerId, positionCommand(0.9, 0.9));

        assertThat(stored.getPosition().getDx()).isEqualTo(0.9);
    }

    private PostIt storedPostIt() {
        Users owner = Users.builder().id(ownerId).name("문주인").build();
        Users author = Users.builder().id(authorId).name("작성자").build();
        Door door = Door.builder().id(UUID.randomUUID()).user(owner).build();

        return PostIt.builder()
                .id(postItId)
                .ownerDoor(door)
                .authorUser(author)
                .message("원본 내용")
                .visibleToPublic(true)
                .position(Position.builder().dx(0.1).dy(0.2).build())
                .build();
    }

    private static PostItCommand positionCommand(final double dx, final double dy) {
        return PostItCommand.builder()
                .positionParam(PositionParam.builder().dx(dx).dy(dy).build())
                .build();
    }
}
