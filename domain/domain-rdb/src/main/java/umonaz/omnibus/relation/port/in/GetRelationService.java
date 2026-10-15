package umonaz.omnibus.relation.port.in;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;

public interface GetRelationService {

    /* 내가 다른 사용자에게 보낸, 아직 처리되지 않은(pending) 인연 요청 목록을 조회 */
    public Page<RelationTargetUserResponse> executeBySent(final Pageable pageable, final UUID userId);

    /* 다른 사용자가 나에게 보낸, 아직 처리되지 않은(pending) 인연 요청 목록을 조회 */
    public Page<RelationRequesterReponse> executeByReceived(final Pageable pageable, final UUID userId);

    /* 다른 사용자가 나에게 보낸 요청 중 아직 확인하지 않은 건수를 조회 */
    public long countUnreadReceived(final UUID userId);

    /* 내가 맺은 모든 인연 목록을 조회 */
    public Page<RelationDetailReponse> executeByDetails(final Pageable pageable, final UUID userId);
}
