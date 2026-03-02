package umonaz.omnibus.relation.port.in;

import java.util.UUID;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;

public interface RegisterRelationService {

    public Relation register( final UUID ownerId, final RelationCommand relationCommand );

} 