package umonaz.omnibus.relation.port.in;

import java.util.UUID;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;

public interface EditRelationService {

    public Relation patch(final UUID relationId, UUID userId, final RelationPatchCommand relationPatchCommand);

    public Relation dismissSent(final UUID relationId, final UUID userId);

    public Relation markReceivedAsRead(final UUID relationId, final UUID userId);
}
