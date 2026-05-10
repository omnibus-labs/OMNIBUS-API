package umonaz.omnibus.relation.port.in;

import java.util.UUID;

public interface DeleteRelationService {

    public boolean delete(final UUID relationId, UUID userId);
}
