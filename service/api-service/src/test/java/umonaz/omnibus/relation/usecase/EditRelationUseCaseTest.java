package umonaz.omnibus.relation.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.exception.RelationInvalidRequestException;
import umonaz.omnibus.relation.exception.RelationNotFoundException;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("EditRelationUseCase")
class EditRelationUseCaseTest {

    @Mock
    private RelationWriterPort.Saver relationSaver;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private UserLoader userLoader;

    @Mock
    private RelationMapper relationMapper;

    @Mock
    private RelationRequestPolicy relationRequestPolicy;

    @Mock
    private RegisterRelationValidator registerRelationValidator;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private EditRelationUseCase editRelationUseCase;

    @Nested
    @DisplayName("patch — 관계명 수정")
    class PatchRelationName {

        @Test
        @DisplayName("status 없이 관계명만 수정하면 역방향 관계 생성 없이 매핑 후 저장한다")
        void patch_relationNameOnly_savesWithoutReverseRelation() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation = Relation.builder()
                    .id(relationId)
                    .status(Status.ACCEPTED)
                    .relationName("친구")
                    .build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().relationName("동료").build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            Relation result = editRelationUseCase.patch(relationId, userId, command);

            then(userLoader).shouldHaveNoInteractions();
            then(registerRelationValidator).shouldHaveNoInteractions();
            then(eventPublisher).shouldHaveNoInteractions();
            then(relationMapper).should().patchMap(relation, command);
            then(relationSaver).should(times(1)).execute(relation);
            assertThat(result).isEqualTo(relation);
        }

        @Test
        @DisplayName("당사자가 아니면 RelationNotFoundException 전파")
        void patch_notParticipant_propagatesException() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().relationName("동료").build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId))
                    .willThrow(new RelationNotFoundException());

            assertThatThrownBy(() -> editRelationUseCase.patch(relationId, userId, command))
                    .isInstanceOf(RelationNotFoundException.class);

            then(relationSaver).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("patch — 친구 요청 수락")
    class PatchStatus {

        @Test
        @DisplayName("PENDING 관계를 수락하면 역방향 관계를 함께 생성한다")
        void patch_acceptPending_createsReverseRelation() {
            UUID relationId = UUID.randomUUID();
            UUID requesterId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Users requester = Users.builder().id(requesterId).build();
            Users me = Users.builder().id(userId).build();
            Relation relation = Relation.builder()
                    .id(relationId)
                    .user(requester)
                    .relationUser(me)
                    .status(Status.PENDING)
                    .relationName("동료")
                    .build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(userLoader.loadByIds(List.of(requesterId, userId))).willReturn(List.of(requester, me));
            given(relationSaver.execute(any(Relation.class))).willReturn(relation);

            editRelationUseCase.patch(relationId, userId, command);

            ArgumentCaptor<Relation> captor = ArgumentCaptor.forClass(Relation.class);
            then(relationSaver).should(times(2)).execute(captor.capture());
            Relation reverseRelation = captor.getAllValues().get(0);
            assertThat(reverseRelation.getUser()).isEqualTo(me);
            assertThat(reverseRelation.getRelationUser()).isEqualTo(requester);
            assertThat(reverseRelation.getStatus()).isEqualTo(Status.ACCEPTED);
            assertThat(reverseRelation.getRelationName()).isEqualTo("동료");
            // 수락자가 보낸 적 없는 요청이므로 수락자의 보낸 요청 목록에는 잡히지 않아야 한다.
            assertThat(reverseRelation.isDismissed()).isTrue();
            then(relationMapper).should().patchMap(relation, command);
            // 요청을 보낸 사람에게 「수락되었다」를 알린다. 수락한 본인에게는 보내지 않는다.
            then(eventPublisher)
                    .should()
                    .publish(new PushRequestedEvent(
                            PushCategory.INYEON_ACCEPTANCE, requesterId, userId, relationId, null));
        }

        @Test
        @DisplayName("수락자가 인연 정원을 채웠으면 LimitExceededRelationException 발생 후 역방향 관계를 생성하지 않는다")
        void patch_accepterAtLimit_throwsLimitExceeded() {
            UUID relationId = UUID.randomUUID();
            UUID requesterId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Users requester = Users.builder().id(requesterId).build();
            Users me = Users.builder().id(userId).build();
            Relation relation = Relation.builder()
                    .id(relationId)
                    .user(requester)
                    .relationUser(me)
                    .status(Status.PENDING)
                    .build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(userLoader.loadByIds(List.of(requesterId, userId))).willReturn(List.of(requester, me));
            given(registerRelationValidator.validateMaxLimitNotExceeded(me))
                    .willThrow(new LimitExceededRelationException());

            assertThatThrownBy(() -> editRelationUseCase.patch(relationId, userId, command))
                    .isInstanceOf(LimitExceededRelationException.class);

            then(relationSaver).shouldHaveNoInteractions();
            then(relationMapper).shouldHaveNoInteractions();
            then(eventPublisher).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("수락 시 정원 검증 대상은 요청자가 아니라 수락자다")
        void patch_accept_validatesAccepterOnly() {
            UUID relationId = UUID.randomUUID();
            UUID requesterId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Users requester = Users.builder().id(requesterId).build();
            Users me = Users.builder().id(userId).build();
            Relation relation = Relation.builder()
                    .id(relationId)
                    .user(requester)
                    .relationUser(me)
                    .status(Status.PENDING)
                    .build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(userLoader.loadByIds(List.of(requesterId, userId))).willReturn(List.of(requester, me));
            given(relationSaver.execute(any(Relation.class))).willReturn(relation);

            editRelationUseCase.patch(relationId, userId, command);

            then(registerRelationValidator).should().validateMaxLimitNotExceeded(me);
            then(registerRelationValidator).should(never()).validateMaxLimitNotExceeded(requester);
        }

        @Test
        @DisplayName("이미 ACCEPTED 상태면 역방향 관계를 다시 생성하지 않는다")
        void patch_alreadyAccepted_skipsReverseRelation() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation = Relation.builder()
                    .id(relationId)
                    .status(Status.ACCEPTED)
                    .relationName("친구")
                    .build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            editRelationUseCase.patch(relationId, userId, command);

            then(userLoader).shouldHaveNoInteractions();
            then(relationSaver).should(times(1)).execute(relation);
        }
    }

    @Nested
    @DisplayName("patch — 만료된 요청")
    class PatchExpired {

        @Test
        @DisplayName("EXPIRED 상태의 요청은 수락/거절할 수 없다")
        void patch_expiredStatus_throwsInvalidRequest() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.EXPIRED).build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);

            assertThatThrownBy(() -> editRelationUseCase.patch(relationId, userId, command))
                    .isInstanceOf(RelationInvalidRequestException.class);

            then(relationSaver).shouldHaveNoInteractions();
            then(userLoader).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("만료 배치 전이라도 보관 기간이 지난 대기중 요청은 수락할 수 없다")
        void patch_overduePending_throwsInvalidRequest() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.PENDING).build();
            relation.setCreatedAt(Timestamp.from(Instant.now().minus(31, ChronoUnit.DAYS)));
            RelationPatchCommand command =
                    RelationPatchCommand.builder().status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationRequestPolicy.isExpired(relation.getCreatedAt())).willReturn(true);

            assertThatThrownBy(() -> editRelationUseCase.patch(relationId, userId, command))
                    .isInstanceOf(RelationInvalidRequestException.class);

            then(relationSaver).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("만료된 요청이어도 관계명만 수정하는 요청은 그대로 처리된다")
        void patch_expiredButRelationNameOnly_isAllowed() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.EXPIRED).build();
            RelationPatchCommand command =
                    RelationPatchCommand.builder().relationName("친구").build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            editRelationUseCase.patch(relationId, userId, command);

            then(relationSaver).should(times(1)).execute(relation);
        }
    }

    @Nested
    @DisplayName("dismissSent — 보낸 요청 숨김")
    class DismissSent {

        @Test
        @DisplayName("PENDING 상태의 보낸 요청을 숨김 처리하고 저장한다")
        void dismissSent_pending_marksDismissedAndSaves() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.PENDING).build();
            given(relationLoader.loadByIdAndUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            Relation result = editRelationUseCase.dismissSent(relationId, userId);

            assertThat(relation.isDismissed()).isTrue();
            assertThat(result).isEqualTo(relation);
            then(relationSaver).should(times(1)).execute(relation);
            then(userLoader).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("이미 숨김 처리된 요청을 다시 숨겨도 예외 없이 처리된다 (멱등)")
        void dismissSent_alreadyDismissed_isIdempotent() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation = Relation.builder()
                    .id(relationId)
                    .status(Status.PENDING)
                    .dismissed(true)
                    .build();
            given(relationLoader.loadByIdAndUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            Relation result = editRelationUseCase.dismissSent(relationId, userId);

            assertThat(result.isDismissed()).isTrue();
            then(relationSaver).should(times(1)).execute(relation);
        }

        @Test
        @DisplayName("수락된 보낸 요청도 숨김 처리하고 저장한다")
        void dismissSent_accepted_marksDismissedAndSaves() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            Relation result = editRelationUseCase.dismissSent(relationId, userId);

            assertThat(relation.isDismissed()).isTrue();
            // 숨김은 목록 노출만 끄므로 인연(status)은 그대로 유지된다.
            assertThat(relation.getStatus()).isEqualTo(Status.ACCEPTED);
            assertThat(result).isEqualTo(relation);
            then(relationSaver).should(times(1)).execute(relation);
        }

        @Test
        @DisplayName("목록에 노출되지 않는 거절/만료된 요청은 RelationInvalidRequestException 발생")
        void dismissSent_concludedWithoutAcceptance_throwsInvalidRequest() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.REJECTED).build();
            given(relationLoader.loadByIdAndUserId(relationId, userId)).willReturn(relation);

            assertThatThrownBy(() -> editRelationUseCase.dismissSent(relationId, userId))
                    .isInstanceOf(RelationInvalidRequestException.class);

            assertThat(relation.isDismissed()).isFalse();
            then(relationSaver).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("요청을 보낸 본인이 아니면 RelationNotFoundException 전파")
        void dismissSent_notSender_propagatesException() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            given(relationLoader.loadByIdAndUserId(relationId, userId)).willThrow(new RelationNotFoundException());

            assertThatThrownBy(() -> editRelationUseCase.dismissSent(relationId, userId))
                    .isInstanceOf(RelationNotFoundException.class);

            then(relationSaver).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("markReceivedAsRead — 받은 요청 확인")
    class MarkReceivedAsRead {

        @Test
        @DisplayName("PENDING 상태의 받은 요청을 확인 처리하고 저장한다")
        void markReceivedAsRead_pending_marksReadAndSaves() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.PENDING).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            Relation result = editRelationUseCase.markReceivedAsRead(relationId, userId);

            assertThat(relation.isRead()).isTrue();
            assertThat(relation.getReadAt()).isNotNull();
            assertThat(result).isEqualTo(relation);
            then(relationSaver).should(times(1)).execute(relation);
        }

        @Test
        @DisplayName("확인해도 요청의 상태는 대기중으로 유지된다")
        void markReceivedAsRead_keepsPendingStatus() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.PENDING).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            editRelationUseCase.markReceivedAsRead(relationId, userId);

            assertThat(relation.getStatus()).isEqualTo(Status.PENDING);
        }

        @Test
        @DisplayName("이미 확인한 요청을 다시 확인해도 최초 확인 시각을 덮어쓰지 않는다 (멱등)")
        void markReceivedAsRead_alreadyRead_keepsFirstReadAt() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Timestamp firstReadAt = Timestamp.from(Instant.now().minus(1, ChronoUnit.DAYS));
            Relation relation = Relation.builder()
                    .id(relationId)
                    .status(Status.PENDING)
                    .readAt(firstReadAt)
                    .build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationSaver.execute(relation)).willReturn(relation);

            Relation result = editRelationUseCase.markReceivedAsRead(relationId, userId);

            assertThat(result.getReadAt()).isEqualTo(firstReadAt);
            then(relationSaver).should(times(1)).execute(relation);
        }

        @Test
        @DisplayName("이미 수락된 요청은 확인할 수 없다")
        void markReceivedAsRead_notPending_throwsInvalidRequest() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.ACCEPTED).build();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);

            assertThatThrownBy(() -> editRelationUseCase.markReceivedAsRead(relationId, userId))
                    .isInstanceOf(RelationInvalidRequestException.class);

            assertThat(relation.isRead()).isFalse();
            then(relationSaver).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("만료 배치 전이라도 보관 기간이 지난 요청은 확인할 수 없다")
        void markReceivedAsRead_overduePending_throwsInvalidRequest() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            Relation relation =
                    Relation.builder().id(relationId).status(Status.PENDING).build();
            relation.setCreatedAt(Timestamp.from(Instant.now().minus(31, ChronoUnit.DAYS)));
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId)).willReturn(relation);
            given(relationRequestPolicy.isExpired(relation.getCreatedAt())).willReturn(true);

            assertThatThrownBy(() -> editRelationUseCase.markReceivedAsRead(relationId, userId))
                    .isInstanceOf(RelationInvalidRequestException.class);

            assertThat(relation.isRead()).isFalse();
            then(relationSaver).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("요청을 받은 본인이 아니면 RelationNotFoundException 전파")
        void markReceivedAsRead_notRecipient_propagatesException() {
            UUID relationId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();
            given(relationLoader.loadByIdAndRelationUserId(relationId, userId))
                    .willThrow(new RelationNotFoundException());

            assertThatThrownBy(() -> editRelationUseCase.markReceivedAsRead(relationId, userId))
                    .isInstanceOf(RelationNotFoundException.class);

            then(relationSaver).shouldHaveNoInteractions();
        }
    }
}
