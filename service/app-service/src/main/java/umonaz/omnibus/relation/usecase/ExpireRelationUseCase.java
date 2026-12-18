package umonaz.omnibus.relation.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.port.in.ExpireRelationService;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class ExpireRelationUseCase implements ExpireRelationService {

    private final RelationWriterPort.Expirer relationExpirer;

    private final RelationRequestPolicy relationRequestPolicy;

    @Override
    @Transactional
    public int expireOverdueRequests() {
        return relationExpirer.execute(relationRequestPolicy.expirationThreshold());
    }
}
