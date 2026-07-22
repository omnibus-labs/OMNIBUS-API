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

    /**
     * 보관 기간이 지난 대기중 요청을 만료 처리한다.
     * 발신자에게는 거절과 동일하게 "목록에서 사라짐"으로만 보이며, 별도의 알림은 발생시키지 않는다.
     */
    @Override
    @Transactional
    public int expireOverdueRequests() {
        return relationExpirer.execute(relationRequestPolicy.expirationThreshold());
    }
}
