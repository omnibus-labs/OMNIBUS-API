package umonaz.omnibus.relation.rdb.port.out;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import umonaz.omnibus.relation.rdb.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.rdb.projection.relation.RelationRequestReponse;

public interface RelationLoader {
    
    public Page<RelationRequestReponse> loadByUserId(Pageable pageable,UUID userId);

    public Page<RelationDetailReponse> loadByUserIdWithDetails(Pageable pageable,UUID userId);
}
