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
    }

    non-sealed interface Expirer extends RelationWriterPort {
        /**
         * threshold 이전에 생성된 대기중 요청을 만료 처리하고, 처리된 건수를 반환한다.
         */
        public int execute(final Timestamp threshold);
    }
}
