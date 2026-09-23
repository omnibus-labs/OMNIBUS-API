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
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.port.out.PostItSaver;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.PrimarySetting;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterPostItUseCase — 공개 범위(visibleToPublic) 검증")
class RegisterPostItUseCaseTest {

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
        registerPostItUseCase = useCaseWith(true);
    }

    /**
     * 권한 검증 스위치({@code omnibus.postit.owner-only.require-entitlement})를 켜거나 끈 유즈케이스.
     *
     * <p>켠 쪽이 기본이라 {@code setUp} 에서 만들어 두고, 끈 쪽은 완화 정책을 확인하는 테스트에서만 새로 만든다.
     */
    private RegisterPostItUseCase useCaseWith(final boolean requireEntitlement) {
        return new RegisterPostItUseCase(
                postitSaver,
                userLoader,
                postItAttachQuota,
                new OwnerOnlyVisibilityValidator(relationLoader, ownerOnlyEntitlementConsumer, requireEntitlement),
                userBlockRepository,
                doorActivityNotifier);
    }

    private Users author(final boolean premium) {
        return Users.builder()
                .id(authorId)
                .name("author")
                .primarySetting(PrimarySetting.builder().isPremium(premium).build())
                .build();
    }

    private Users ownerWithDoor() {
        Door door = Door.builder().id(UUID.randomUUID()).build();
        Users owner = Users.builder().id(ownerId).name("owner").build();
        owner.setRelationShip(door);
        return owner;
    }

    private PostItCommand command(final Boolean visibleToPublic) {
        return PostItCommand.builder()
                .message("안녕하세요!")
                .color(Color.PINK)
                .positionParam(PositionParam.builder().dx(0.3).dy(0.5).build())
                .visibleToPublic(visibleToPublic)
                .build();
    }

    private void givenUsers(final Users author) {
        given(userLoader.loadByIds(anyList())).willReturn(List.of(author, ownerWithDoor()));
        given(postitSaver.execute(any())).willAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("전체 공개(true)는 인연/권한 검증 없이 성공한다")
    void visibleToPublicTrue_succeedsWithoutChecks() {
        givenUsers(author(false));

        PostIt result = registerPostItUseCase.register(authorId, ownerId, command(true));

        assertThat(result.getVisibleToPublic()).isTrue();
        verify(relationLoader, never()).existsAcceptedBetween(any(), any());
        verify(ownerOnlyEntitlementConsumer, never()).consumeOwnerOnlyVisibilityEntitlement(any());
    }

    @Test
    @DisplayName("visibleToPublic 생략(null) 시 전체 공개(true)로 저장된다")
    void visibleToPublicOmitted_defaultsToTrue() {
        givenUsers(author(false));

        PostIt result = registerPostItUseCase.register(authorId, ownerId, command(null));

        assertThat(result.getVisibleToPublic()).isTrue();
        verify(relationLoader, never()).existsAcceptedBetween(any(), any());
    }

    @Test
    @DisplayName("인연이면 문 주인에게만 공개(false)를 추가 과금 없이 허용한다")
    void ownerOnly_relation_succeeds() {
        givenUsers(author(false));
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(true);

        PostIt result = registerPostItUseCase.register(authorId, ownerId, command(false));

        assertThat(result.getVisibleToPublic()).isFalse();
        verify(ownerOnlyEntitlementConsumer, never()).consumeOwnerOnlyVisibilityEntitlement(any());
    }

    @Test
    @DisplayName("비인연이라도 유료 권한을 보유하면 문 주인에게만 공개(false)를 허용한다")
    void ownerOnly_nonRelationWithEntitlement_succeeds() {
        givenUsers(author(true));
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(false);
        given(ownerOnlyEntitlementConsumer.consumeOwnerOnlyVisibilityEntitlement(any()))
                .willReturn(true);

        PostIt result = registerPostItUseCase.register(authorId, ownerId, command(false));

        assertThat(result.getVisibleToPublic()).isFalse();
    }

    @Test
    @DisplayName("검증을 끄면 비인연·유료 권한 없이도 문 주인에게만 공개(false)로 저장된다")
    void ownerOnly_entitlementCheckDisabled_succeeds() {
        givenUsers(author(false));

        PostIt result = useCaseWith(false).register(authorId, ownerId, command(false));

        assertThat(result.getVisibleToPublic()).isFalse();
        verify(relationLoader, never()).existsAcceptedBetween(any(), any());
        verify(ownerOnlyEntitlementConsumer, never()).consumeOwnerOnlyVisibilityEntitlement(any());
    }

    @Test
    @DisplayName("비인연 + 유료 권한 미보유 시 문 주인에게만 공개(false)를 거부한다")
    void ownerOnly_nonRelationWithoutEntitlement_throws() {
        given(userLoader.loadByIds(anyList())).willReturn(List.of(author(false), ownerWithDoor()));
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(false);
        given(ownerOnlyEntitlementConsumer.consumeOwnerOnlyVisibilityEntitlement(any()))
                .willReturn(false);

        assertThatThrownBy(() -> registerPostItUseCase.register(authorId, ownerId, command(false)))
                .isInstanceOf(OwnerOnlyVisibilityNotAllowedException.class);

        verify(postitSaver, never()).execute(any());
    }
}
