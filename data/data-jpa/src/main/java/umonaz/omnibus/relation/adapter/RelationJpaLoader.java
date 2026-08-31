package umonaz.omnibus.relation.adapter;

import static umonaz.omnibus.asset.domain.model.QAsset.*;
import static umonaz.omnibus.asset.projection.QAssetAlias.*;
import static umonaz.omnibus.decoration.domain.model.QHandle.*;
import static umonaz.omnibus.decoration.domain.model.QPaint.*;
import static umonaz.omnibus.decoration.domain.model.QSign.*;
import static umonaz.omnibus.decoration.domain.model.vo.QHandleVariant.*;
import static umonaz.omnibus.door.domain.model.QCurrentDoorDecoration.*;
import static umonaz.omnibus.door.domain.model.QCurrentSign.*;
import static umonaz.omnibus.door.domain.model.QDoor.*;
import static umonaz.omnibus.relation.domain.model.QRelation.*;
import static umonaz.omnibus.users.domain.model.entity.QUsers.*;
import static umonaz.omnibus.users.projection.QUsersAlias.*;

import com.querydsl.core.group.GroupBy;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationRequesterReponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;
import umonaz.omnibus.relation.exception.RelationNotFoundException;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.relation.repository.RelationRepository;

@Loader
@RequiredArgsConstructor
public class RelationJpaLoader implements RelationLoader {

    private final RelationRepository relationRepository;
    private final JPAQueryFactory jpaQueryFactory;
    private final RelationRequestPolicy relationRequestPolicy;

    @Override
    public Relation loadById(UUID relationId) {
        return relationRepository.findById(relationId).orElseThrow(RelationNotFoundException::new);
    }

    @Override
    public List<Relation> loadByUserIdAndRelationUserId(UUID userId, UUID relationUserId) {
        return relationRepository.findByUserIdAndRelationUserId(userId, relationUserId);
    }

    @Override
    public boolean existsAcceptedBetween(UUID userId, UUID relationUserId) {
        return relationRepository.existsBetweenByStatus(Status.ACCEPTED, userId, relationUserId);
    }

    /** 후보가 비면 조회하지 않는다. 빈 IN 목록은 JPA 구현마다 다루는 방식이 갈린다. */
    @Override
    public Set<UUID> loadAcceptedPartnerIds(UUID userId, Collection<UUID> candidateUserIds) {
        if (candidateUserIds.isEmpty()) {
            return Set.of();
        }

        return Set.copyOf(relationRepository.findAcceptedPartnerIdsIn(Status.ACCEPTED, userId, candidateUserIds));
    }

    @Override
    public Relation loadByIdAndRelationUserId(UUID relationId, UUID relationUserId) {
        return relationRepository
                .findByIdAndRelationUserId(relationId, relationUserId)
                .orElseThrow(RelationNotFoundException::new);
    }

    @Override
    public Relation loadByIdAndParticipantId(UUID relationId, UUID userId) {
        return relationRepository
                .findByIdAndParticipantId(relationId, userId)
                .orElseThrow(RelationNotFoundException::new);
    }

    @Override
    public Relation loadByIdAndUserId(UUID relationId, UUID userId) {
        return relationRepository.findByIdAndUserId(relationId, userId).orElseThrow(RelationNotFoundException::new);
    }

    @Override
    public Page<RelationTargetUserResponse> loadByUserIdAndPeddingWithSent(Pageable pageable, UUID userId) {
        return new PageImpl<>(
                jpaQueryFactory
                        .select(RelationTargetUserResponse.of(relation))
                        .from(relation)
                        .leftJoin(relation.relationUser, qRelationUser)
                        .leftJoin(qRelationUser.image, asset)
                        .where(relation.id.in(getSentRelationIds(pageable, userId)))
                        .fetch(),
                pageable,
                jpaQueryFactory
                        .select(relation.count())
                        .from(relation)
                        .where(sentCondition(userId))
                        .fetchOne());
    }

    @Override
    public Page<RelationRequesterReponse> loadByUserIdAndPeddingWithReceived(Pageable pageable, UUID userId) {
        return new PageImpl<>(
                jpaQueryFactory
                        .selectFrom(relation)
                        .leftJoin(relation.user, qUser)
                        .leftJoin(qUser.image, asset)
                        .where(relation.id.in(getReceivedRelationIds(pageable, userId)))
                        .transform(GroupBy.groupBy(relation.id).list(RelationRequesterReponse.of(relation))),
                pageable,
                jpaQueryFactory
                        .select(relation.count())
                        .from(relation)
                        .where(receivedPendingCondition(userId))
                        .fetchOne());
    }

    @Override
    public Page<RelationDetailReponse> loadByUserIdWithDetails(Pageable pageable, UUID userId) {
        return new PageImpl<>(
                jpaQueryFactory
                        .selectFrom(relation)
                        .leftJoin(relation.user, users)
                        .leftJoin(users.door, door)
                        .leftJoin(door.currentDoorDecoration, currentDoorDecoration)
                        .leftJoin(currentDoorDecoration.paint, paint)
                        .leftJoin(currentDoorDecoration.handle, handle)
                        .leftJoin(handle.variants, handleVariant)
                        .on(handleVariant.slot.lower().eq(paint.handleColorName.lower()))
                        .leftJoin(currentDoorDecoration.signs, currentSign)
                        .leftJoin(currentSign.sign, sign)
                        .leftJoin(paint.image, qPaintImage)
                        .leftJoin(handle.image, qHandleImage)
                        .leftJoin(sign.image, qSignImage)
                        .leftJoin(handleVariant.image, qHandleVariantImage)
                        .leftJoin(users.image, qUserImage)
                        .where(relation.id.in(getRelationIdsWithStatus(pageable, userId)))
                        .transform(GroupBy.groupBy(relation.id, currentDoorDecoration.id)
                                .list(RelationDetailReponse.of(
                                        relation, users, currentDoorDecoration, qHandleVariantImage, currentSign))),
                pageable,
                jpaQueryFactory
                        .select(relation.count())
                        .from(relation)
                        .where(concludedCondition(userId))
                        .fetchOne());
    }

    /**
     * 미확인 건수는 목록과 같은 조건(받은 요청 + 대기중 + 보관 기간 내)에 확인 시각 없음만 더해 센다.
     * 목록에서 빠지는 요청(수락/거절/만료)이 뱃지에만 남지 않도록 조건을 공유한다.
     */
    @Override
    public long countUnreadReceived(UUID userId) {
        Long unreadCount = jpaQueryFactory
                .select(relation.count())
                .from(relation)
                .where(receivedPendingCondition(userId).and(relation.readAt.isNull()))
                .fetchOne();

        return unreadCount == null ? 0L : unreadCount;
    }

    private List<UUID> getRelationIdsWithStatus(final Pageable pageable, final UUID userId) {
        return jpaQueryFactory
                .select(relation.id)
                .from(relation)
                .where(concludedCondition(userId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    private List<UUID> getSentRelationIds(final Pageable pageable, final UUID userId) {
        return jpaQueryFactory
                .select(relation.id)
                .from(relation)
                .where(sentCondition(userId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    private List<UUID> getReceivedRelationIds(final Pageable pageable, final UUID userId) {
        return jpaQueryFactory
                .select(relation.id)
                .from(relation)
                .where(receivedPendingCondition(userId))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    /**
     * 보낸 요청 목록: 대기중인 요청과 수락된 요청을 함께 노출한다.
     * 수락 뒤에도 사용자가 직접 숨기기 전까지 남으므로, 발신자는 자신이 신청한 이력을 계속 확인할 수 있다.
     * 거절(rejected)/만료(expired)된 요청은 그대로 제외되므로, 발신자는 여전히 사라진 사유를 구분할 수 없다.
     *
     * <p>보관 기간은 응답을 기다리는 동안에만 의미가 있으므로 수락된 요청에는 적용하지 않는다.
     * 수락 시 생기는 역방향 관계는 숨김 상태로 저장되어 수락자의 목록에는 잡히지 않는다.
     */
    private BooleanExpression sentCondition(final UUID userId) {
        return relation.user
                .id
                .eq(userId)
                .and(relation.dismissed.isFalse())
                .and(relation.status.eq(Status.PENDING).and(notOverdue()).or(relation.status.eq(Status.ACCEPTED)));
    }

    /**
     * 받은 요청 목록: 보관 기간이 지난 요청은 만료 배치 실행 전이라도 노출하지 않는다.
     */
    private BooleanExpression receivedPendingCondition(final UUID userId) {
        return relation.relationUser
                .id
                .eq(userId)
                .and(relation.status.eq(Status.PENDING))
                .and(notOverdue());
    }

    /**
     * 친구 목록: 수락된 관계만 노출한다. (거절/만료된 요청이 친구로 보이지 않도록 한다.)
     */
    private BooleanExpression concludedCondition(final UUID userId) {
        return relation.relationUser.id.eq(userId).and(relation.status.eq(Status.ACCEPTED));
    }

    /**
     * 만료 배치가 아직 실행되지 않아 status 가 pending 으로 남아 있는 요청도 조회 시점에 동일하게 제외한다.
     */
    private BooleanExpression notOverdue() {
        return relation.createdAt.goe(relationRequestPolicy.expirationThreshold());
    }
}
