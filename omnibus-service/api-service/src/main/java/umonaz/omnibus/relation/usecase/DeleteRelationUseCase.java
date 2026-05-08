package umonaz.omnibus.relation.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.exception.RelationDeleteFailedException;
import umonaz.omnibus.relation.port.in.DeleteRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeleteRelationUseCase implements DeleteRelationService {

    private final RelationRepository relationRepository;
    private final RelationLoader relationLoader;

    @Override
    @Transactional
    public boolean delete(UUID relationId) {
        try {
            Relation relation = relationLoader.loadById(relationId);
            relationRepository.deleteByUserIdAndRelationUserId(
                    relation.getUser().getId(), relation.getRelationUser().getId());
            return true;
        } catch (Exception e) {
            throw new RelationDeleteFailedException();
        }
    }
}
