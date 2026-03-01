package umonaz.omnibus.relation.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.repository.RelationRepository;

@Saver
@RequiredArgsConstructor
public class RelationJpaSaver implements RelationWriterPort.Saver{

    private final RelationRepository relationRepository;

    @Override
    public Relation execute(Relation relation) {
        return relationRepository.save(relation);
    }

}
