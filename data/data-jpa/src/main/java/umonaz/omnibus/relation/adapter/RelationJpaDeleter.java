package umonaz.omnibus.relation.adapter;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.exception.RelationNotFoundException;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.repository.RelationRepository;

@Deleter
@RequiredArgsConstructor
public class RelationJpaDeleter implements RelationWriterPort.Deleter {

    private final RelationRepository relationRepository;

    @Override
    public boolean execute(final UUID relationId) {
        try {
            relationRepository.deleteById(relationId);
            return true;
        } catch (Exception e) {
            throw new RelationNotFoundException();
        }
    }

    @Override
    public boolean execute(UUID relationId, UUID userId) {
        try {
            relationRepository.deleteByIdAndUserId(relationId, userId);
            return true;
        } catch (Exception e) {
            throw new RelationNotFoundException();
        }
    }

    @Override
    public int executeAcceptedBetween(UUID userId, UUID relationUserId) {
        return relationRepository.deleteBetweenByStatus(Status.ACCEPTED, userId, relationUserId);
    }
}
