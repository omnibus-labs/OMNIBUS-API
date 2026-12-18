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

    private BooleanExpression sentCondition(final UUID userId) {
        return relation.user
                .id
                .eq(userId)
                .and(relation.dismissed.isFalse())
                .and(relation.status.eq(Status.PENDING).and(notOverdue()).or(relation.status.eq(Status.ACCEPTED)));
    }

    private BooleanExpression receivedPendingCondition(final UUID userId) {
        return relation.relationUser
                .id
                .eq(userId)
                .and(relation.status.eq(Status.PENDING))
                .and(notOverdue());
    }

    private BooleanExpression concludedCondition(final UUID userId) {
        return relation.relationUser.id.eq(userId).and(relation.status.eq(Status.ACCEPTED));
    }

    private BooleanExpression notOverdue() {
        return relation.createdAt.goe(relationRequestPolicy.expirationThreshold());
    }
}
