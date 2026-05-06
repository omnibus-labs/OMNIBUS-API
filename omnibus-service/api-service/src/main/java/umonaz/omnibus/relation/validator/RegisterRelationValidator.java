package umonaz.omnibus.relation.validator;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.exception.AlreadyRegisteredRelationException;
import umonaz.omnibus.relation.exception.LimitExceededRelationException;
import umonaz.omnibus.relation.exception.RelationInvalidRequestException;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.service.annotation.Validator;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@Validator
@RequiredArgsConstructor
public class RegisterRelationValidator {

    private final static int MAX_RELATION_LIMIT = 50;

    private final RelationLoader relationLoader;
    private final UserLoader userLoader;

    // 이미 등록된 유저에 대한 예외처리
    @Transactional(readOnly = true)
    public void validateDuplicate( final UUID ownerId, final UUID authorId ) {
        if( !relationLoader.loadByUserIdAndRelationUserId(ownerId, authorId).isEmpty() ){
            throw new AlreadyRegisteredRelationException();
        }
    }

    
    // 친구 최대 등록 인원 초과에 대한 예외처리
    @Transactional(readOnly = true)
    public Users validateMaxLimitNotExceeded( Users ownerUser ) {
        if( ownerUser.getRelation().size() > MAX_RELATION_LIMIT ) {
            throw new LimitExceededRelationException();
        }
        
        return ownerUser;
    }

    // 존재하지 않는 유저에 대한 예외처리
    @Transactional(readOnly = true)
    public Map<UUID,Users> validateUser( final UUID ownerId, final UUID authorId ) {
        final List<Users> users = userLoader.loadByIds(List.of(ownerId,authorId));

        if( users.size() != 2 ) {
            throw new RelationInvalidRequestException();
        }

        return users.stream().collect(
                Collectors.toMap(Users::getId, user -> user)
        );
    }

}
