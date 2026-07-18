package umonaz.omnibus.relation.port.out;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;

public interface RelationLoader {

    public Page<RelationTargetUserResponse> loadByUserIdAndPeddingWithSent(Pageable pageable, UUID userId);

    public Page<RelationRequesterReponse> loadByUserIdAndPeddingWithReceived(Pageable pageable, UUID userId);

    public Page<RelationDetailReponse> loadByUserIdWithDetails(Pageable pageable, UUID userId);

    public Relation loadByIdAndRelationUserId(UUID relationId, UUID relationUserId);

    public Relation loadByIdAndUserId(UUID relationId, UUID userId);

    public Relation loadById(UUID relationId);

    public List<Relation> loadByUserIdAndRelationUserId(UUID userId, UUID relationUserId);
}
