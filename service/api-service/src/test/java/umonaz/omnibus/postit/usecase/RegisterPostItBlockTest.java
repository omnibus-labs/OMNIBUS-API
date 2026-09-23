package umonaz.omnibus.postit.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.PostItBlockedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.port.out.PostItSaver;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterPostItUseCase — 차단 관계 검증")
class RegisterPostItBlockTest {

    @Mock
    private PostItAttachQuota postItAttachQuota;

    @Mock
    private PostItSaver postitSaver;

    @Mock
    private UserLoader userLoader;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private OwnerOnlyEntitlementConsumer ownerOnlyEntitlementConsumer;

    @Mock
    private UserBlockRepository userBlockRepository;

    @Mock
    private DoorActivityNotifier doorActivityNotifier;

    private RegisterPostItUseCase registerPostItUseCase;

    private UUID authorId;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        authorId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        registerPostItUseCase = new RegisterPostItUseCase(
                postitSaver,
                userLoader,
                postItAttachQuota,
                new OwnerOnlyVisibilityValidator(relationLoader, ownerOnlyEntitlementConsumer, false),
                userBlockRepository,
                doorActivityNotifier);
    }

    private void givenUsers() {
        Door door = Door.builder().id(UUID.randomUUID()).build();
        Users owner = Users.builder().id(ownerId).name("문주인").build();
        owner.setRelationShip(door);

        given(userLoader.loadByIds(anyList()))
                .willReturn(List.of(Users.builder().id(authorId).name("작성자").build(), owner));
    }

    private PostItCommand command() {
        return PostItCommand.builder()
                .message("안녕하세요!")
                .color(Color.PINK)
                .positionParam(PositionParam.builder().dx(0.3).dy(0.5).build())
                .build();
    }

    @Test
    @DisplayName("차단 관계가 없으면 포스트잇을 붙일 수 있다")
    void notBlocked_succeeds() {
        givenUsers();
        given(postitSaver.execute(any())).willAnswer(invocation -> invocation.getArgument(0));

        PostIt result = registerPostItUseCase.register(authorId, ownerId, command());

        assertThat(result.getMessage()).isEqualTo("안녕하세요!");
    }

    @Test
    @DisplayName("문 주인이 나를 차단했으면 포스트잇을 붙일 수 없다")
    void blockedByDoorOwner_throws() {
        givenUsers();
        given(userBlockRepository.existsByBlockerIdAndBlockedId(ownerId, authorId))
                .willReturn(true);

        assertThatThrownBy(() -> registerPostItUseCase.register(authorId, ownerId, command()))
                .isInstanceOf(PostItBlockedException.class);

        verify(postitSaver, never()).execute(any());
    }

    @Test
    @DisplayName("내가 문 주인을 차단했어도 포스트잇을 붙일 수 없다")
    void blockedDoorOwner_throws() {
        givenUsers();
        given(userBlockRepository.existsByBlockerIdAndBlockedId(ownerId, authorId))
                .willReturn(false);
        given(userBlockRepository.existsByBlockerIdAndBlockedId(authorId, ownerId))
                .willReturn(true);

        assertThatThrownBy(() -> registerPostItUseCase.register(authorId, ownerId, command()))
                .isInstanceOf(PostItBlockedException.class);

        verify(postitSaver, never()).execute(any());
    }
}
