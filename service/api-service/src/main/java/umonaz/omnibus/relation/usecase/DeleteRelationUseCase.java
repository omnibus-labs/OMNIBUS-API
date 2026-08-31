package umonaz.omnibus.relation.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.exception.RelationDeleteFailedException;
import umonaz.omnibus.relation.port.in.DeleteRelationService;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.port.out.RelationWriterPort;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class DeleteRelationUseCase implements DeleteRelationService {

    private final RelationLoader relationLoader;
    private final RelationWriterPort.Deleter relationDeleter;

    /**
     * 인연 끊기와 받은 요청 거절이 같은 엔드포인트를 쓰므로 관계 상태로 갈라 처리한다.
     *
     * <p>수락된 인연은 수락 시점에 방향별 두 행(owner→target, target→owner)으로 저장된다.
     * 요청자 행만 지우면 상대방의 인연 목록(GET /api/relation/friendships)은 상대 행을 그대로 들고 있어
     * 끊은 사실이 반영되지 않고, 남은 행 때문에 재신청도 RELATION-002 로 막힌다.
     * 그래서 끊기는 두 행을 한 트랜잭션에서 함께 지운다.
     *
     * <p>대기중/거절/만료 관계에는 역방향 행이 아직 없으므로 해당 행만 지운다.
     * 지난 요청 이력까지 지우면 재요청 횟수 제한이 초기화되므로 범위를 넓히지 않는다.
     */
    @Override
    @Transactional
    public boolean delete(UUID relationId, UUID userId) {
        try {
            final Relation relation = relationLoader.loadByIdAndParticipantId(relationId, userId);

            if (Status.ACCEPTED.equals(relation.getStatus())) {
                relationDeleter.executeAcceptedBetween(
                        relation.getUser().getId(), relation.getRelationUser().getId());
                return true;
            }

            relationDeleter.execute(relationId, userId);
            return true;
        } catch (BusinessException e) {
            // 없는 관계·권한 없는 관계(RELATION-003)를 삭제 실패(500)로 덮지 않는다.
            throw e;
        } catch (Exception e) {
            throw new RelationDeleteFailedException();
        }
    }
}
