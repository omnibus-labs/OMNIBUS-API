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

    private boolean isActive(final Relation relation) {
        return switch (relation.getStatus()) {
            case ACCEPTED -> true;
            case PENDING -> !relationRequestPolicy.isExpired(relation.getCreatedAt());
            case REJECTED, EXPIRED -> false;
        };
    }
}
