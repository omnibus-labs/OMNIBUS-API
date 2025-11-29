package umonaz.omnibus.relation.query;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import umonaz.omnibus.relation.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.projection.relation.RelationRequestReponse;

@Repository
public interface RelationRepositoryQueryDsl {

    Page<RelationRequestReponse> findAllByUserId(Pageable pageable,final UUID userId);

    Page<RelationDetailReponse> findAllConCluded(Pageable pageable,final UUID userId);
} 