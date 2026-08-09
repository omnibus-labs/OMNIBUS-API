package umonaz.omnibus.relation.adapter;

import java.sql.Timestamp;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Updater;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.relation.repository.RelationRepository;

@Updater
@RequiredArgsConstructor
public class RelationJpaExpirer implements RelationWriterPort.Expirer {

    private final RelationRepository relationRepository;

    @Override
    public int execute(final Timestamp threshold) {
        return relationRepository.updateStatusToExpired(
                Status.PENDING, Status.EXPIRED, threshold, Timestamp.from(Instant.now()));
    }
}
