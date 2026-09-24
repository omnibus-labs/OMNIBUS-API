package umonaz.omnibus.relation.facade;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;
import umonaz.omnibus.relation.port.in.DeleteRelationService;
import umonaz.omnibus.relation.port.in.EditRelationService;
import umonaz.omnibus.relation.port.in.GetRelationService;
import umonaz.omnibus.relation.port.in.RegisterRelationService;
import umonaz.omnibus.relation.service.RelationService;

@Service
@RequiredArgsConstructor
public class RelationFacade implements RelationService {

    private final GetRelationService getRelationService;
    private final RegisterRelationService registerRelationService;
    private final EditRelationService editRelationService;
    private final DeleteRelationService deleteRelationService;

    @Override
    public Relation createRelation(final UUID ownerId, RelationCommand relationCommand) {
        return registerRelationService.register(ownerId, relationCommand);
    }

    @Override
    public void deleteRelation(final String relationId, UUID userId) {
        deleteRelationService.delete(UUID.fromString(relationId), userId);
    }

    @Override
    public Page<RelationTargetUserResponse> findSentRelationRequests(Pageable pageable, UUID userId) {
        return getRelationService.executeBySent(pageable, userId);
    }

    @Override
    public Page<RelationRequesterReponse> findReceivedRelationRequests(Pageable pageable, UUID userId) {
        return getRelationService.executeByReceived(pageable, userId);
    }

    @Override
    public Page<RelationDetailReponse> findRelationsByConCluded(Pageable pageable, UUID userId) {
        return getRelationService.executeByDetails(pageable, userId);
    }

    @Override
    public Relation patchRelation(
            final String relationId, final UUID userId, final RelationPatchCommand relationPatchCommand) {
        return editRelationService.patch(UUID.fromString(relationId), userId, relationPatchCommand);
    }

    @Override
    public void dismissSentRelation(final String relationId, final UUID userId) {
        editRelationService.dismissSent(UUID.fromString(relationId), userId);
    }

    @Override
    public Relation markReceivedRelationAsRead(final String relationId, final UUID userId) {
        return editRelationService.markReceivedAsRead(UUID.fromString(relationId), userId);
    }

    @Override
    public long countUnreadReceivedRelationRequests(final UUID userId) {
        return getRelationService.countUnreadReceived(userId);
    }
}
