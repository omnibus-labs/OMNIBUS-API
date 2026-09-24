package umonaz.omnibus.relation.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.exception.AlreadyRegisteredRelationException;
import umonaz.omnibus.relation.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.exception.RelationRequestLimitExceededException;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterRelationValidator")
class RegisterRelationValidatorTest {

    private static final int REQUEST_TTL_DAYS = 30;
    private static final int MAX_REQUEST_COUNT = 3;
    private static final int MAX_RELATION_LIMIT = 50;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private UserLoader userLoader;

    private RegisterRelationValidator registerRelationValidator;

    private UUID ownerId;
    private UUID targetId;

    @BeforeEach
    void setUp() {
        registerRelationValidator = new RegisterRelationValidator(
                relationLoader, userLoader, new RelationRequestPolicy(REQUEST_TTL_DAYS, MAX_REQUEST_COUNT));
        ownerId = UUID.randomUUID();
        targetId = UUID.randomUUID();
    }

    private Relation relation(final UUID senderId, final UUID receiverId, final Status status, final int daysAgo) {
        Relation relation = Relation.builder()
                .id(UUID.randomUUID())
                .user(Users.builder().id(senderId).build())
                .relationUser(Users.builder().id(receiverId).build())
                .status(status)
                .build();
        relation.setCreatedAt(Timestamp.from(Instant.now().minus(daysAgo, ChronoUnit.DAYS)));
        return relation;
    }

    @Nested
    @DisplayName("validateRequestable — 진행중인 관계")
    class ActiveRelation {

        @Test
        @DisplayName("대기중인 요청이 있으면 AlreadyRegisteredRelationException 발생")
        void pending_throwsAlreadyRegistered() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(relation(ownerId, targetId, Status.PENDING, 1)));

            assertThatThrownBy(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .isInstanceOf(AlreadyRegisteredRelationException.class);
        }

        @Test
        @DisplayName("이미 수락된 관계가 있으면 AlreadyRegisteredRelationException 발생")
        void accepted_throwsAlreadyRegistered() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(relation(ownerId, targetId, Status.ACCEPTED, 100)));

            assertThatThrownBy(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .isInstanceOf(AlreadyRegisteredRelationException.class);
        }
    }

    @Nested
    @DisplayName("validateRequestable — 종료된 관계 재요청")
    class TerminatedRelation {

        @Test
        @DisplayName("거절된 요청만 있으면 재요청을 허용한다")
        void rejected_allowsRequest() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(relation(ownerId, targetId, Status.REJECTED, 10)));

            assertThatCode(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("만료된 요청만 있으면 거절과 동일하게 재요청을 허용한다")
        void expired_allowsRequest() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(relation(ownerId, targetId, Status.EXPIRED, 40)));

            assertThatCode(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("만료 배치 전이라도 보관 기간이 지난 대기중 요청은 종료된 것으로 본다")
        void overduePending_allowsRequest() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(relation(ownerId, targetId, Status.PENDING, REQUEST_TTL_DAYS + 1)));

            assertThatCode(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validateRequestable — 재요청 횟수 제한")
    class RequestLimit {

        @Test
        @DisplayName("동일 상대에게 보낸 요청이 3회면 RelationRequestLimitExceededException 발생")
        void maxCountReached_throwsRequestLimitExceeded() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(IntStream.range(0, MAX_REQUEST_COUNT)
                            .mapToObj(index -> relation(ownerId, targetId, Status.REJECTED, index + 1))
                            .toList());

            assertThatThrownBy(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .isInstanceOf(RelationRequestLimitExceededException.class);
        }

        @Test
        @DisplayName("거절/만료가 섞여 3회여도 사유와 무관하게 동일하게 차단된다")
        void mixedTerminalStatuses_throwsSameException() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(
                            relation(ownerId, targetId, Status.REJECTED, 3),
                            relation(ownerId, targetId, Status.EXPIRED, 2),
                            relation(ownerId, targetId, Status.EXPIRED, 1)));

            assertThatThrownBy(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .isInstanceOf(RelationRequestLimitExceededException.class);
        }

        @Test
        @DisplayName("상대가 나에게 보낸 요청은 내 재요청 횟수에 포함되지 않는다")
        void countsOnlyOwnRequests() {
            given(relationLoader.loadByUserIdAndRelationUserId(ownerId, targetId))
                    .willReturn(List.of(
                            relation(ownerId, targetId, Status.REJECTED, 5),
                            relation(ownerId, targetId, Status.REJECTED, 4),
                            relation(targetId, ownerId, Status.REJECTED, 3)));

            assertThatCode(() -> registerRelationValidator.validateRequestable(ownerId, targetId))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validateMaxLimitNotExceeded — 인연 인원 제한")
    class MaxLimit {

        @Test
        @DisplayName("거절/만료된 요청은 인원 수에 포함하지 않는다")
        void terminatedRelations_areNotCounted() {
            Users owner = Users.builder().id(ownerId).build();
            IntStream.range(0, 60).forEach(index -> owner.getRelation()
                    .add(relation(ownerId, UUID.randomUUID(), Status.REJECTED, index + 1)));

            assertThatCode(() -> registerRelationValidator.validateMaxLimitNotExceeded(owner))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("진행중인 관계가 제한을 넘으면 LimitExceededRelationException 발생")
        void activeRelations_throwLimitExceeded() {
            Users owner = Users.builder().id(ownerId).build();
            IntStream.range(0, 60).forEach(index -> owner.getRelation()
                    .add(relation(ownerId, UUID.randomUUID(), Status.ACCEPTED, index + 1)));

            assertThatThrownBy(() -> registerRelationValidator.validateMaxLimitNotExceeded(owner))
                    .isInstanceOf(LimitExceededRelationException.class);
        }

        @Test
        @DisplayName("정원 직전(49명)이면 한 자리가 남아 있으므로 통과한다")
        void justBelowLimit_passes() {
            Users owner = ownerWithActiveRelations(MAX_RELATION_LIMIT - 1);

            assertThatCode(() -> registerRelationValidator.validateMaxLimitNotExceeded(owner))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("정원(50명)에 도달하면 초과 전이라도 LimitExceededRelationException 발생")
        void atLimit_throwsLimitExceeded() {
            Users owner = ownerWithActiveRelations(MAX_RELATION_LIMIT);

            assertThatThrownBy(() -> registerRelationValidator.validateMaxLimitNotExceeded(owner))
                    .isInstanceOf(LimitExceededRelationException.class);
        }

        @Test
        @DisplayName("보관 기간이 남은 대기중 요청도 정원에 포함한다")
        void validPendingRequests_areCounted() {
            Users owner = Users.builder().id(ownerId).build();
            IntStream.range(0, MAX_RELATION_LIMIT)
                    .forEach(index -> owner.getRelation().add(relation(ownerId, UUID.randomUUID(), Status.PENDING, 1)));

            assertThatThrownBy(() -> registerRelationValidator.validateMaxLimitNotExceeded(owner))
                    .isInstanceOf(LimitExceededRelationException.class);
        }

        @Test
        @DisplayName("보관 기간이 지난 대기중 요청은 자리를 반납한 것으로 보아 정원에서 제외한다")
        void overduePendingRequests_areNotCounted() {
            Users owner = ownerWithActiveRelations(MAX_RELATION_LIMIT - 1);
            owner.getRelation().add(relation(ownerId, UUID.randomUUID(), Status.PENDING, REQUEST_TTL_DAYS + 1));

            assertThatCode(() -> registerRelationValidator.validateMaxLimitNotExceeded(owner))
                    .doesNotThrowAnyException();
        }

        private Users ownerWithActiveRelations(final int count) {
            Users owner = Users.builder().id(ownerId).build();
            IntStream.range(0, count).forEach(index -> owner.getRelation()
                    .add(relation(ownerId, UUID.randomUUID(), Status.ACCEPTED, index + 1)));
            return owner;
        }
    }
}
