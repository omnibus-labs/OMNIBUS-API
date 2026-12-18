package umonaz.omnibus.relation.port.out;

import java.sql.Timestamp;
import java.util.UUID;
import umonaz.omnibus.relation.domain.model.Relation;

public sealed interface RelationWriterPort
        permits RelationWriterPort.Saver, RelationWriterPort.Deleter, RelationWriterPort.Expirer {

    non-sealed interface Saver extends RelationWriterPort {
        public Relation execute(final Relation relation);
    }

    non-sealed interface Deleter extends RelationWriterPort {
        public boolean execute(final UUID relationId);

        public boolean execute(final UUID relationId, final UUID userId);

        public int executeAcceptedBetween(final UUID userId, final UUID relationUserId);
    }

    non-sealed interface Expirer extends RelationWriterPort {
        public int execute(final Timestamp threshold);
    }
}
