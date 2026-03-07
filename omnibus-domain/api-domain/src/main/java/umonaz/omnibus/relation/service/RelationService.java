package umonaz.omnibus.relation.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequestReponse;

public interface RelationService {

    public Page<RelationRequestReponse> findSentRelationRequests(final Pageable pageable,final String userId);

    public Page<RelationRequestReponse> findReceivedRelationRequests(final Pageable pageable,final String userId);

    public Page<RelationDetailReponse> findRelationsByConCluded( final Pageable pageable, final String userId );

    public Relation createRelation( final String ownerId ,final RelationCommand relationCommand );

    public Relation patchRelation( final String relationId,final RelationCommand relationCommand );

    public void deleteRelation(final String relationId);
} 
