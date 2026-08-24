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

    /**
     * 인연을 하나 더 맺을 자리가 남아 있는지 검증한다. (최대 {@value #MAX_RELATION_LIMIT}명)
     *
     * <p>정원에 포함하는 것은 사용자가 보유한 <b>진행중인 관계</b>, 즉 수락 완료(ACCEPTED)된 인연과 아직 보관 기간이 남은
     * 대기중(PENDING) 요청이다. 대기중 요청을 세지 않으면 정원이 남은 상태에서 요청만 대량으로 쌓아 둔 뒤 상대방들이
     * 순차적으로 수락하는 것만으로 정원을 넘길 수 있으므로, 신청 시점에 자리를 선점하는 방식으로 계산한다.
     * 거절(REJECTED)·만료(EXPIRED)된 관계는 자리를 반납한 것으로 보아 제외한다.
     *
     * <p>이미 정원을 채운 사용자는 관계가 하나 더 늘어나는 요청을 수행할 수 없으므로, 초과가 아니라 도달한 시점부터 차단한다.
     */
    @Transactional(readOnly = true)
    public Users validateMaxLimitNotExceeded(Users ownerUser) {
        final long activeCount =
                ownerUser.getRelation().stream().filter(this::isActive).count();

        if (activeCount >= MAX_RELATION_LIMIT) {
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
