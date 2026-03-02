package umonaz.omnibus.relation.port.in;

import java.util.UUID;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;

public interface EditRelationService {

    public Relation patch( final UUID relationId, final RelationCommand relationCommand );

} 
