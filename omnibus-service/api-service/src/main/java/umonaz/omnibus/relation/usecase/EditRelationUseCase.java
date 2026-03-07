package umonaz.omnibus.relation.usecase;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.port.in.EditRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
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

    @Override
    @Transactional
    public Relation patch( UUID relationId, UUID userId, RelationPatchCommand relationPatchCommand ) {
        Relation relation = relationLoader.loadByIdAndRelationUserId( relationId, userId );

        // 친구 요청 수락 시, 양방향으로 친구 관계가 생성되어야 함. (ex. A가 B에게 친구 요청을 보냈고, B가 수락하면 A와 B는 서로 친구 관계가 되어야 함.)
        // 이미 Relation이 ACCEPTED 상태가 아닌 경우에만 역방향 친구 관계를 생성해야함
        if( relationPatchCommand.status().equals( Status.ACCEPTED ) && !relation.getStatus().equals( Status.ACCEPTED ) ){
            accept( relation , userId, relation.getRelationName() );
        }

        relationMapper.patchMap(relation, relationPatchCommand);
        
        return relationSaver.execute(relation);
    }

    private void accept( Relation relation, UUID userId, RelationName relationName ) {

        final UUID relationUserId = relation.getUser().getId();

        // 유저 조회
        Map<UUID, Users> loadUsers = userLoader.loadByIds( List.of( relationUserId, userId ) )
                                               .stream()
                                               .collect( Collectors.toMap( Users::getId, Function.identity() ) );
        
        
        // 역방향 친구 관계 생성
        /**
         * 요청을 받을 때 기준은( '나' 가 relation 즉 target )이므로 
         * 역방향 친구 관계를 생성할 때 기준은( '나'는 owner, '상대방' 이 relation 즉 target )이 된다.
         */
        Users ownerUser = loadUsers.get( userId );

        Users relationUser = loadUsers.get( relationUserId );

        Relation reverseRelation = Relation.builder()
                                           .relationName( relationName )
                                           .status( Status.ACCEPTED )
                                           .build();
        
        ownerUser.setRelationShip( relationUser, reverseRelation );

        relationSaver.execute(reverseRelation);
    }



}
