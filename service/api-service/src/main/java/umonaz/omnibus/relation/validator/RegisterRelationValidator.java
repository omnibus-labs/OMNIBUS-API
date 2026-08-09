package umonaz.omnibus.relation.validator;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.exception.AlreadyRegisteredRelationException;
import umonaz.omnibus.relation.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.exception.RelationInvalidRequestException;
import umonaz.omnibus.relation.exception.RelationRequestLimitExceededException;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.service.annotation.Validator;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@Validator
@RequiredArgsConstructor
public class RegisterRelationValidator {

    private static final int MAX_RELATION_LIMIT = 50;

    private final RelationLoader relationLoader;
    private final UserLoader userLoader;

    private final RelationRequestPolicy relationRequestPolicy;

    /**
     * 요청 가능 여부를 검증한다.
     *
     * <p>진행중(대기/수락)인 관계가 있으면 중복 요청으로 차단하고, 종료된(거절/만료) 관계만 남아 있으면 재요청을 허용한다.
     * 재요청 횟수 제한은 종료 사유를 구분하지 않고 동일하게 적용되므로, 발신자는 응답만으로 거절 여부를 알 수 없다.
     */
    @Transactional(readOnly = true)
    public void validateRequestable(final UUID ownerId, final UUID authorId) {
        final List<Relation> relations = relationLoader.loadByUserIdAndRelationUserId(ownerId, authorId);

        if (relations.stream().anyMatch(this::isActive)) {
            throw new AlreadyRegisteredRelationException();
        }

        final long sentCount = relations.stream()
                .filter(relation -> relation.getUser().getId().equals(ownerId))
                .count();

        if (sentCount >= relationRequestPolicy.getMaxRequestCount()) {
            throw new RelationRequestLimitExceededException();
        }
    }

    // 친구 최대 등록 인원 초과에 대한 예외처리 (종료된 요청은 인원 수에 포함하지 않는다)
    @Transactional(readOnly = true)
    public Users validateMaxLimitNotExceeded(Users ownerUser) {
        final long activeCount =
                ownerUser.getRelation().stream().filter(this::isActive).count();

        if (activeCount > MAX_RELATION_LIMIT) {
            throw new LimitExceededRelationException();
        }

        return ownerUser;
    }

    // 존재하지 않는 유저에 대한 예외처리
    @Transactional(readOnly = true)
    public Map<UUID, Users> validateUser(final UUID ownerId, final UUID authorId) {
        final List<Users> users = userLoader.loadByIds(List.of(ownerId, authorId));

        if (users.size() != 2) {
            throw new RelationInvalidRequestException();
        }

        return users.stream().collect(Collectors.toMap(Users::getId, user -> user));
    }

    /**
     * 아직 유효한 관계인지 여부. 보관 기간이 지난 대기중 요청은 만료 배치 실행 전이라도 종료된 것으로 본다.
     */
    private boolean isActive(final Relation relation) {
        return switch (relation.getStatus()) {
            case ACCEPTED -> true;
            case PENDING -> !relationRequestPolicy.isExpired(relation.getCreatedAt());
            case REJECTED, EXPIRED -> false;
        };
    }
}
