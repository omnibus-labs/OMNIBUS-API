package umonaz.omnibus.relation.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.port.in.RegisterRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class RegisterRelationUseCase implements RegisterRelationService {

    private final UserLoader userLoader;

    private final RelationLoader relationLoader;
    private final RelationWriterPort.Saver relationSaver;

    @Override
    @Transactional
    public Relation register( UUID ownerId, RelationCommand relationCommand) {
        UUID authorId = UUID.fromString( relationCommand.targetId() ); 

        relationLoader.loadByUserIdAndRelationUserId(ownerId, authorId).ifPresent( relation -> {
            throw new UnsupportedOperationException("이미 등록된 인원입니다");
        });

        List<Users> users = userLoader.loadByIds(List.of(ownerId,authorId));

        Map<UUID, Users> map = users.stream().collect(
                Collectors.toMap(user -> user.getId(), user -> user)
        );

        Relation rel = relationCommand.toEntity();

        Users ownerUser = map.get(ownerId);
        Users targetUser = map.get(authorId);
        ownerUser.setRelationShip(targetUser, rel);

        return relationSaver.execute(rel);
    }

}
