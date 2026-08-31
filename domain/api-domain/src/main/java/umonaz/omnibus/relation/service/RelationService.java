package umonaz.omnibus.relation.service;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;

public interface RelationService {

    public Page<RelationTargetUserResponse> findSentRelationRequests(final Pageable pageable, final UUID userId);

    public Page<RelationRequesterReponse> findReceivedRelationRequests(final Pageable pageable, final UUID userId);

    public Page<RelationDetailReponse> findRelationsByConCluded(final Pageable pageable, final UUID userId);

    public Relation createRelation(final UUID userId, final RelationCommand relationCommand);

    public Relation patchRelation(
            final String relationId, final UUID userId, final RelationPatchCommand relationPatchCommand);

    public void deleteRelation(final String relationId, final UUID userId);

    public void dismissSentRelation(final String relationId, final UUID userId);

    public Relation markReceivedRelationAsRead(final String relationId, final UUID userId);

    public long countUnreadReceivedRelationRequests(final UUID userId);
}
