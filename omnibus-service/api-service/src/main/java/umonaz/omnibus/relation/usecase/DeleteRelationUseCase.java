package umonaz.omnibus.relation.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.relation.exception.RelationDeleteFailedException;
import umonaz.omnibus.relation.port.in.DeleteRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeleteRelationUseCase implements DeleteRelationService {

    private final RelationWriterPort.Deleter relationDeleter;

    @Override
    @Transactional
    public boolean delete(UUID relationId,UUID userId) {
        try {
            relationDeleter.execute( relationId, userId );
            return true;
        } catch (Exception e) {
            throw new RelationDeleteFailedException();
        }
    }
}
