package umonaz.omnibus.relation.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.exception.RelationDeleteFailedException;
import umonaz.omnibus.relation.exception.RelationNotFoundException;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.users.domain.model.entity.Users;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteRelationUseCase")
class DeleteRelationUseCaseTest {

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private RelationWriterPort.Deleter relationDeleter;

    @InjectMocks
    private DeleteRelationUseCase deleteRelationUseCase;

    private UUID relationId;
    private UUID ownerId;
    private UUID targetId;

    @BeforeEach
    void setUp() {
        relationId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        targetId = UUID.randomUUID();
    }

    private Relation relation(final Status status) {
        return Relation.builder()
                .id(relationId)
                .user(Users.builder().id(ownerId).build())
                .relationUser(Users.builder().id(targetId).build())
                .status(status)
                .build();
    }

    @Nested
    @DisplayName("인연 끊기 — 수락된 관계")
    class DeleteAcceptedRelation {

        @Test
        @DisplayName("수락된 관계를 끊으면 양방향 relation 행이 함께 삭제된다")
        void delete_accepted_deletesBothDirections() {
            given(relationLoader.loadByIdAndParticipantId(relationId, targetId)).willReturn(relation(Status.ACCEPTED));
            given(relationDeleter.executeAcceptedBetween(ownerId, targetId)).willReturn(2);

            assertThat(deleteRelationUseCase.delete(relationId, targetId)).isTrue();

            then(relationDeleter).should().executeAcceptedBetween(ownerId, targetId);
            then(relationDeleter).should(never()).execute(relationId, targetId);
        }

        @Test
        @DisplayName("끊기를 요청한 쪽이 owner 여도 같은 pair 를 기준으로 삭제한다")
        void delete_accepted_byOwner_deletesSamePair() {
            given(relationLoader.loadByIdAndParticipantId(relationId, ownerId)).willReturn(relation(Status.ACCEPTED));
            given(relationDeleter.executeAcceptedBetween(ownerId, targetId)).willReturn(2);

            deleteRelationUseCase.delete(relationId, ownerId);

            then(relationDeleter).should().executeAcceptedBetween(ownerId, targetId);
        }
    }

    @Nested
    @DisplayName("받은 요청 거절 — 수락 전 관계")
    class DeletePendingRelation {

        @Test
        @DisplayName("대기중 요청을 거절하면 해당 행만 삭제한다")
        void delete_pending_deletesOnlyRequestedRow() {
            given(relationLoader.loadByIdAndParticipantId(relationId, targetId)).willReturn(relation(Status.PENDING));

            assertThat(deleteRelationUseCase.delete(relationId, targetId)).isTrue();

            then(relationDeleter).should().execute(relationId, targetId);
            then(relationDeleter).should(never()).executeAcceptedBetween(ownerId, targetId);
        }

        @Test
        @DisplayName("만료된 요청도 지난 요청 이력을 건드리지 않고 해당 행만 삭제한다")
        void delete_expired_deletesOnlyRequestedRow() {
            given(relationLoader.loadByIdAndParticipantId(relationId, targetId)).willReturn(relation(Status.EXPIRED));

            deleteRelationUseCase.delete(relationId, targetId);

            then(relationDeleter).should().execute(relationId, targetId);
            then(relationDeleter).should(never()).executeAcceptedBetween(ownerId, targetId);
        }
    }

    @Nested
    @DisplayName("권한 검증")
    class Authorization {

        @Test
        @DisplayName("관계의 당사자가 아니면 RelationNotFoundException 을 그대로 전파한다")
        void delete_notParticipant_throwsNotFound() {
            UUID strangerId = UUID.randomUUID();
            given(relationLoader.loadByIdAndParticipantId(relationId, strangerId))
                    .willThrow(new RelationNotFoundException());

            assertThatThrownBy(() -> deleteRelationUseCase.delete(relationId, strangerId))
                    .isInstanceOf(RelationNotFoundException.class);

            then(relationDeleter).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("삭제 도중 예기치 못한 오류가 나면 RelationDeleteFailedException 으로 감싼다")
        void delete_unexpectedError_throwsDeleteFailed() {
            given(relationLoader.loadByIdAndParticipantId(relationId, targetId)).willReturn(relation(Status.ACCEPTED));
            willThrow(new IllegalStateException("DB down"))
                    .given(relationDeleter)
                    .executeAcceptedBetween(ownerId, targetId);

            assertThatThrownBy(() -> deleteRelationUseCase.delete(relationId, targetId))
                    .isInstanceOf(RelationDeleteFailedException.class);
        }
    }
}
