package umonaz.omnibus.relation.usecase;

import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.port.in.RegisterRelationService;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.validator.RegisterRelationValidator;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;

@UseCase
@RequiredArgsConstructor
public class RegisterRelationUseCase implements RegisterRelationService {

    private final RelationWriterPort.Saver relationSaver;

    private final RegisterRelationValidator registerRelationValidator;

    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public Relation register(UUID ownerId, RelationCommand relationCommand) {
        UUID authorId = UUID.fromString(relationCommand.targetId());

        // 존재하지 않는 유저 에 대한 예외처리
        Map<UUID, Users> validateUserMap = registerRelationValidator.validateUser(ownerId, authorId);

        // 이미 진행중인 관계 / 재요청 횟수 초과에 대한 예외처리
        registerRelationValidator.validateRequestable(ownerId, authorId);

        Relation relation = relationCommand.toEntity();

        // 친구 최대 등록 인원 초과에 대한 예외처리
        Users ownerUser = registerRelationValidator.validateMaxLimitNotExceeded(validateUserMap.get(ownerId));
        Users targetUser = validateUserMap.get(authorId);

        // 연관관계 설정
        ownerUser.setRelationShip(targetUser, relation);

        // 관계 등록
        Relation registered = relationSaver.execute(relation);

        // 요청받은 사람에게 푸시를 요청한다. 보낼지는 커밋 뒤 그 사람의 inyeonRequest 설정이 가른다.
        eventPublisher.publish(new PushRequestedEvent(
                PushCategory.INYEON_REQUEST, targetUser.getId(), ownerId, registered.getId(), null));

        return registered;
    }
}
