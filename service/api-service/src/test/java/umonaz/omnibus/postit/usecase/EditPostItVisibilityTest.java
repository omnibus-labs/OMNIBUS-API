package umonaz.omnibus.postit.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.mapper.PostItMapper;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.PrimarySetting;

@ExtendWith(MockitoExtension.class)
@DisplayName("EditPostItUseCase — 공개 범위(visibleToPublic) 수정")
class EditPostItVisibilityTest {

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
        postItId = UUID.randomUUID();
        authorId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        editPostItUseCase = useCaseWith(true);
    }

    /**
     * 권한 검증 스위치({@code omnibus.postit.owner-only.require-entitlement})를 켜거나 끈 유즈케이스.
     *
     * <p>켠 쪽이 기본이라 {@code setUp} 에서 만들어 두고, 끈 쪽은 완화 정책을 확인하는 테스트에서만 새로 만든다.
     */
    private EditPostItUseCase useCaseWith(final boolean requireEntitlement) {
        return new EditPostItUseCase(
                postitLoader,
                postitMapper,
                new OwnerOnlyVisibilityValidator(relationLoader, ownerOnlyEntitlementConsumer, requireEntitlement));
    }

    private PostIt storedPostIt(final boolean visibleToPublic, final boolean authorIsPremium) {
        Users owner = Users.builder().id(ownerId).name("문주인").build();
        Users author = Users.builder()
                .id(authorId)
                .name("작성자")
                .primarySetting(
                        PrimarySetting.builder().isPremium(authorIsPremium).build())
                .build();
        Door door = Door.builder().id(UUID.randomUUID()).user(owner).build();

        return PostIt.builder()
                .id(postItId)
                .ownerDoor(door)
                .authorUser(author)
                .visibleToPublic(visibleToPublic)
                .build();
    }

    private PostItCommand command(final Boolean visibleToPublic) {
        return PostItCommand.builder()
                .message("수정된 내용")
                .visibleToPublic(visibleToPublic)
                .build();
    }

    @Test
    @DisplayName("visibleToPublic 을 보내지 않으면 검증 없이 통과하고 기존 값은 매퍼가 유지한다")
    void omittedVisibility_skipsValidation() {
        PostIt stored = storedPostIt(false, false);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

        editPostItUseCase.patch(postItId, authorId, command(null));

        verify(postitMapper).patchMap(stored, command(null));
        verify(relationLoader, never()).existsAcceptedBetween(authorId, ownerId);
    }

    @Test
    @DisplayName("전체 공개로 바꾸는 요청은 권한 검증 없이 통과한다")
    void switchingToPublic_skipsValidation() {
        PostIt stored = storedPostIt(false, false);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

        editPostItUseCase.patch(postItId, authorId, command(true));

        verify(relationLoader, never()).existsAcceptedBetween(authorId, ownerId);
    }

    @Test
    @DisplayName("인연이면 「문 주인에게만 공개」로 바꿀 수 있다")
    void inyeonCanSwitchToOwnerOnly() {
        PostIt stored = storedPostIt(true, false);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(true);

        PostIt result = editPostItUseCase.patch(postItId, authorId, command(false));

        assertThat(result).isSameAs(stored);
        verify(postitMapper).patchMap(stored, command(false));
    }

    @Test
    @DisplayName("비인연이어도 유료 권한이 있으면 「문 주인에게만 공개」로 바꿀 수 있다")
    void entitledNonInyeonCanSwitchToOwnerOnly() {
        PostIt stored = storedPostIt(true, true);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(false);
        given(ownerOnlyEntitlementConsumer.consumeOwnerOnlyVisibilityEntitlement(stored.getAuthorUser()))
                .willReturn(true);

        editPostItUseCase.patch(postItId, authorId, command(false));

        verify(postitMapper).patchMap(stored, command(false));
    }

    @Test
    @DisplayName("비인연이고 유료 권한도 없으면 「문 주인에게만 공개」로 바꿀 수 없다")
    void unentitledNonInyeonCannotSwitchToOwnerOnly() {
        PostIt stored = storedPostIt(true, false);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(false);
        given(ownerOnlyEntitlementConsumer.consumeOwnerOnlyVisibilityEntitlement(stored.getAuthorUser()))
                .willReturn(false);

        assertThatThrownBy(() -> editPostItUseCase.patch(postItId, authorId, command(false)))
                .isInstanceOf(OwnerOnlyVisibilityNotAllowedException.class);

        verify(postitMapper, never()).patchMap(stored, command(false));
    }

    @Test
    @DisplayName("검증을 끄면 비인연·유료 권한 없이도 「문 주인에게만 공개」로 바꿀 수 있다")
    void entitlementCheckDisabled_allowsSwitchToOwnerOnly() {
        PostIt stored = storedPostIt(true, false);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

        useCaseWith(false).patch(postItId, authorId, command(false));

        verify(postitMapper).patchMap(stored, command(false));
        verify(relationLoader, never()).existsAcceptedBetween(authorId, ownerId);
    }

    @Test
    @DisplayName("문 주인을 특정할 수 없는 포스트잇은 「문 주인에게만 공개」로 바꿀 수 없다")
    void doorWithoutOwner_cannotSwitchToOwnerOnly() {
        PostIt stored = PostIt.builder()
                .id(postItId)
                .ownerDoor(Door.builder().id(UUID.randomUUID()).build())
                .authorUser(Users.builder().id(authorId).name("작성자").build())
                .visibleToPublic(true)
                .build();
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

        assertThatThrownBy(() -> editPostItUseCase.patch(postItId, authorId, command(false)))
                .isInstanceOf(OwnerOnlyVisibilityNotAllowedException.class);

        verify(relationLoader, never()).existsAcceptedBetween(any(), any());
        verify(postitMapper, never()).patchMap(any(), any());
    }

    @Test
    @DisplayName("이미 비공개인 포스트잇에 같은 값이 다시 와도 권한을 다시 묻지 않는다")
    void alreadyOwnerOnly_skipsRevalidation() {
        PostIt stored = storedPostIt(false, false);
        given(postitLoader.loadEditableById(postItId, authorId)).willReturn(stored);

        editPostItUseCase.patch(postItId, authorId, command(false));

        verify(relationLoader, never()).existsAcceptedBetween(authorId, ownerId);
        verify(postitMapper).patchMap(stored, command(false));
    }
}
