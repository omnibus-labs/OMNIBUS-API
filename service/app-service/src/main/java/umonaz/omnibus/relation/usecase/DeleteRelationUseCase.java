package umonaz.omnibus.relation.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.exception.RelationDeleteFailedException;
import umonaz.omnibus.relation.port.in.DeleteRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeleteRelationUseCase implements DeleteRelationService {

    private final RelationLoader relationLoader;
    private final RelationWriterPort.Deleter relationDeleter;

    @Override
    @Transactional
    public boolean delete(UUID relationId, UUID userId) {
        try {
            final Relation relation = relationLoader.loadByIdAndParticipantId(relationId, userId);

            if (Status.ACCEPTED.equals(relation.getStatus())) {
                relationDeleter.executeAcceptedBetween(
                        relation.getUser().getId(), relation.getRelationUser().getId());
                return true;
            }

            relationDeleter.execute(relationId, userId);
            return true;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new RelationDeleteFailedException();
        }
    }
}
