package umonaz.omnibus.relation.port.out;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;

public interface RelationLoader {

    public Page<RelationTargetUserResponse> loadByUserIdAndPeddingWithSent(Pageable pageable, UUID userId);

    public Page<RelationRequesterReponse> loadByUserIdAndPeddingWithReceived(Pageable pageable, UUID userId);

    public Page<RelationDetailReponse> loadByUserIdWithDetails(Pageable pageable, UUID userId);

    /**
     * 받은 요청 목록에 노출되는 요청 중 아직 확인하지 않은 건수.
     * 알림 뱃지가 현재 페이지가 아니라 목록 전체를 기준으로 표시되도록 목록 조회와 별도로 센다.
     */
    public long countUnreadReceived(UUID userId);

    public Relation loadByIdAndRelationUserId(UUID relationId, UUID relationUserId);

    public Relation loadByIdAndUserId(UUID relationId, UUID userId);

    public Relation loadById(UUID relationId);

    /**
     * 관계의 어느 쪽 당사자로든 참여한 사용자에게 해당 행을 돌려준다. 참여자가 아니면 조회되지 않는다.
     */
    public Relation loadByIdAndParticipantId(UUID relationId, UUID userId);

    public List<Relation> loadByUserIdAndRelationUserId(UUID userId, UUID relationUserId);

    /**
     * 두 사용자가 인연(양방향 수락 완료)인지 여부.
     * 양방향 중 어느 방향이든 ACCEPTED 상태의 관계가 존재하면 true.
     */
    public boolean existsAcceptedBetween(UUID userId, UUID relationUserId);

    /**
     * 후보 사용자들 중 해당 사용자와 인연인 사람들의 id.
     * 목록 응답이 항목마다 {@link #existsAcceptedBetween} 을 부르지 않도록 한 번에 조회한다.
     */
    public Set<UUID> loadAcceptedPartnerIds(UUID userId, Collection<UUID> candidateUserIds);
}
