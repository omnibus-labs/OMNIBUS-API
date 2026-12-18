package umonaz.omnibus.relation.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.exception.RelationErrorCode;
import umonaz.omnibus.relation.exception.RelationInvalidRequestException;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.port.in.EditRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class EditRelationUseCase implements EditRelationService {

    private final RelationWriterPort.Saver relationSaver;

    private final RelationLoader relationLoader;
    private final UserLoader userLoader;

    private final RelationMapper relationMapper;

    private final RelationRequestPolicy relationRequestPolicy;

    private final RegisterRelationValidator registerRelationValidator;

    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public Relation patch(UUID relationId, UUID userId, RelationPatchCommand relationPatchCommand) {
        Relation relation = relationLoader.loadByIdAndRelationUserId(relationId, userId);

        if (relationPatchCommand.status() != null && isExpired(relation)) {
            throw new RelationInvalidRequestException(
                    RelationErrorCode.RELATION_INVALID_REQUEST, "보관 기간이 지나 만료된 요청입니다.");
        }

        if (Status.ACCEPTED.equals(relationPatchCommand.status()) && !Status.ACCEPTED.equals(relation.getStatus())) {
            accept(relation, userId, relation.getRelationName());
        }

        relationMapper.patchMap(relation, relationPatchCommand);

        return relationSaver.execute(relation);
    }

    @Override
    @Transactional
    public Relation dismissSent(UUID relationId, UUID userId) {
        Relation relation = relationLoader.loadByIdAndUserId(relationId, userId);

        if (!Status.PENDING.equals(relation.getStatus()) && !Status.ACCEPTED.equals(relation.getStatus())) {
            throw new RelationInvalidRequestException(
                    RelationErrorCode.RELATION_INVALID_REQUEST, "대기중(pending)이거나 수락된(accepted) 보낸 요청만 숨길 수 있습니다.");
        }

        relation.dismiss();

        return relationSaver.execute(relation);
    }

    @Override
    @Transactional
    public Relation markReceivedAsRead(UUID relationId, UUID userId) {
        Relation relation = relationLoader.loadByIdAndRelationUserId(relationId, userId);

        if (!Status.PENDING.equals(relation.getStatus()) || isExpired(relation)) {
            throw new RelationInvalidRequestException(
                    RelationErrorCode.RELATION_INVALID_REQUEST, "대기중(pending)인 받은 요청만 확인 처리할 수 있습니다.");
        }

        relation.markRead();

        return relationSaver.execute(relation);
    }

    private boolean isExpired(final Relation relation) {
        return Status.EXPIRED.equals(relation.getStatus())
                || (Status.PENDING.equals(relation.getStatus())
                        && relationRequestPolicy.isExpired(relation.getCreatedAt()));
    }

    private void accept(Relation relation, UUID userId, String relationName) {

        final UUID relationUserId = relation.getUser().getId();

        // 유저 조회
        Map<UUID, Users> loadUsers = userLoader.loadByIds(List.of(relationUserId, userId)).stream()
                .collect(Collectors.toMap(Users::getId, Function.identity()));

        // 역방향 친구 관계 생성
        Users ownerUser = loadUsers.get(userId);

        Users relationUser = loadUsers.get(relationUserId);

        registerRelationValidator.validateMaxLimitNotExceeded(ownerUser);

        Relation reverseRelation = Relation.builder()
                .relationName(relationName)
                .status(Status.ACCEPTED)
                .dismissed(true)
                .build();

        ownerUser.setRelationShip(relationUser, reverseRelation);

        relationSaver.execute(reverseRelation);

        eventPublisher.publish(
                new PushRequestedEvent(PushCategory.INYEON_ACCEPTANCE, relationUserId, userId, relation.getId(), null));
    }
}
