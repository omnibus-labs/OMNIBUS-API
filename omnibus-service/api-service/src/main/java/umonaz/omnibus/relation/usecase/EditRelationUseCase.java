package umonaz.omnibus.relation.usecase;

import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.mapper.RelationMapper;
import umonaz.omnibus.relation.port.in.EditRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class EditRelationUseCase implements EditRelationService {

    private final RelationLoader relationLoader;
    
    private final RelationRepository relationRepository;

    private final RelationMapper relationMapper;

    @Override
    @Transactional
    public Relation patch(UUID relationId, RelationCommand relationCommand) {
        Relation relation = relationLoader.loadById( relationId );
        relationMapper.patchMap(relation, relationCommand);
        return relationRepository.save(relation);
    }

}
