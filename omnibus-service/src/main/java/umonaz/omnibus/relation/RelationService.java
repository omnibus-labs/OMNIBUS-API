package umonaz.omnibus.relation;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.rdb.command.RelationCommand;
import umonaz.omnibus.relation.rdb.entity.Relation;
import umonaz.omnibus.relation.rdb.port.out.RelationLoader;
import umonaz.omnibus.relation.rdb.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.rdb.projection.relation.RelationRequestReponse;
import umonaz.omnibus.relation.repository.RelationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class RelationService {

    private final RelationRepository relationRepository;
    private final RelationLoader relationLoader;
    private final RelationMapper relationMapper;

    public Page<RelationRequestReponse> findRelations(final Pageable pageable,final String userId){
        return relationLoader.loadByUserId(pageable, UUID.fromString(userId));
    }

    public Page<RelationDetailReponse> findRelationsByConCluded(final Pageable pageable, final String userId){
        return relationLoader.loadByUserIdWithDetails(pageable, UUID.fromString(userId));
    }

    public Relation findRelation(final UUID relationId){
        return relationRepository.findById(relationId)
                                 .orElseThrow(() -> new UnsupportedOperationException("등록된 요청이 아닙니다."));
    }

    public void existsRelation(final UUID userId, final UUID relationUserId, Consumer<Optional<Relation>> relation){
        relation.accept(relationRepository.findByUserIdAndRelationUserId(userId,relationUserId));
    }

    public Relation createRelation(final RelationCommand relationRequest){
        return relationRepository.save(relationRequest.toEntity());
    }

    public Relation createRelation(final Relation relation){
        return relationRepository.save(relation);
    }


    public Relation patchRelation(final String relationId,final RelationCommand relationRequest){
        Relation relation = findRelation(UUID.fromString(relationId));
        relationMapper.patchMap(relation, relationRequest);
        return relation;
    }

    public void deleteRelation(final UUID relationId){
        relationRepository.deleteById(relationId);
    }

}
