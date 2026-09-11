package umonaz.omnibus.relation.usecase;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

/**
 * 인연 인원 제한(최대 50명)이 신청(POST)과 수락(PATCH) 두 시점에서 각각 누구를 검사하는지 확인하는 플로우 테스트.
 *
 * <p>신청 시점에는 요청자만, 수락 시점에는 수락자만 검사하므로 요청자의 정원이 남아 있어도 수락자의 정원이 찼다면
 * 수락 단계에서 비로소 차단된다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("인연 인원 제한 플로우")
class RelationLimitFlowTest {

    private static final int REQUEST_TTL_DAYS = 30;
    private static final int MAX_REQUEST_COUNT = 3;
    private static final int MAX_RELATION_LIMIT = 50;

    @Mock
    private RelationWriterPort.Saver relationSaver;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private UserLoader userLoader;

    @Mock
    private RelationMapper relationMapper;

    @Mock
    private EventPublisher eventPublisher;

    private RegisterRelationUseCase registerRelationUseCase;
    private EditRelationUseCase editRelationUseCase;

    private UUID requesterId;
    private UUID accepterId;

    @BeforeEach
    void setUp() {
        RelationRequestPolicy relationRequestPolicy = new RelationRequestPolicy(REQUEST_TTL_DAYS, MAX_REQUEST_COUNT);
        RegisterRelationValidator registerRelationValidator =
                new RegisterRelationValidator(relationLoader, userLoader, relationRequestPolicy);

        registerRelationUseCase = new RegisterRelationUseCase(relationSaver, registerRelationValidator, eventPublisher);
        editRelationUseCase = new EditRelationUseCase(
                relationSaver,
                relationLoader,
                userLoader,
                relationMapper,
                relationRequestPolicy,
                registerRelationValidator,
                eventPublisher);

        requesterId = UUID.randomUUID();
        accepterId = UUID.randomUUID();
    }

    @Test
    @DisplayName("케이스 1 — 요청자가 정원(50)을 채웠으면 신청 단계에서 차단된다")
    void requesterAtLimit_blockedOnRegister() {
        Users requester = userWithAcceptedRelations(requesterId, MAX_RELATION_LIMIT);
        Users accepter = userWithAcceptedRelations(accepterId, 40);
        givenBothUsersLoaded(requester, accepter);

        assertThatThrownBy(() -> registerRelationUseCase.register(requesterId, registerCommand()))
                .isInstanceOf(LimitExceededRelationException.class);

        then(relationSaver).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("케이스 2 — 요청자의 정원이 남아 있으면 신청은 성공하고, 정원을 채운 수락자의 수락 단계에서 차단된다")
    void accepterAtLimit_blockedOnAcceptOnly() {
        Users requester = userWithAcceptedRelations(requesterId, 45);
        Users accepter = userWithAcceptedRelations(accepterId, MAX_RELATION_LIMIT);
        givenBothUsersLoaded(requester, accepter);
        given(relationSaver.execute(any(Relation.class))).willAnswer(invocation -> invocation.getArgument(0));

        assertThatCode(() -> registerRelationUseCase.register(requesterId, registerCommand()))
                .doesNotThrowAnyException();

        Relation registered = capturedRegisteredRelation();
        given(relationLoader.loadByIdAndRelationUserId(any(UUID.class), any(UUID.class)))
                .willReturn(registered);

        assertThatThrownBy(() -> editRelationUseCase.patch(UUID.randomUUID(), accepterId, acceptCommand()))
                .isInstanceOf(LimitExceededRelationException.class);

        then(relationMapper).should(never()).patchMap(any(Relation.class), any(RelationPatchCommand.class));
    }

    @Test
    @DisplayName("케이스 3 — 양쪽 모두 정원(50)을 채웠으면 신청 단계에서 먼저 차단된다")
    void bothAtLimit_blockedOnRegister() {
        Users requester = userWithAcceptedRelations(requesterId, MAX_RELATION_LIMIT);
        Users accepter = userWithAcceptedRelations(accepterId, MAX_RELATION_LIMIT);
        givenBothUsersLoaded(requester, accepter);

        assertThatThrownBy(() -> registerRelationUseCase.register(requesterId, registerCommand()))
                .isInstanceOf(LimitExceededRelationException.class);

        then(relationSaver).shouldHaveNoInteractions();
    }

    private void givenBothUsersLoaded(final Users requester, final Users accepter) {
        given(userLoader.loadByIds(List.of(requesterId, accepterId))).willReturn(List.of(requester, accepter));
    }

    private RelationCommand registerCommand() {
        return RelationCommand.builder()
                .relationName("친구")
                .targetId(accepterId.toString())
                .build();
    }

    private RelationPatchCommand acceptCommand() {
        return RelationPatchCommand.builder().status(Status.ACCEPTED).build();
    }

    private Relation capturedRegisteredRelation() {
        ArgumentCaptor<Relation> captor = ArgumentCaptor.forClass(Relation.class);
        then(relationSaver).should().execute(captor.capture());
        return captor.getValue();
    }

    private Users userWithAcceptedRelations(final UUID userId, final int count) {
        Users user = Users.builder().id(userId).build();
        IntStream.range(0, count).forEach(index -> user.getRelation()
                .add(Relation.builder()
                        .id(UUID.randomUUID())
                        .user(user)
                        .relationUser(Users.builder().id(UUID.randomUUID()).build())
                        .status(Status.ACCEPTED)
                        .build()));
        return user;
    }
}
