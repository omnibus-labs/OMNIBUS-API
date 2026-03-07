package umonaz.omnibus.relation.port.out;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequestReponse;

public interface RelationLoader {
    
    public Page<RelationRequestReponse> loadByUserIdAndPeddingWithSent(Pageable pageable,UUID userId);

    public Page<RelationRequestReponse> loadByUserIdAndPeddingWithReceived(Pageable pageable,UUID userId);

    public Page<RelationDetailReponse> loadByUserIdWithDetails(Pageable pageable,UUID userId);

    public Relation loadById( UUID relationId );

    public Optional<Relation> loadByUserIdAndRelationUserId( UUID userId, UUID relationUserId );
}
