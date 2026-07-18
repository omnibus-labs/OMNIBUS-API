package umonaz.omnibus.relation.adapter;

import static umonaz.omnibus.asset.domain.model.QAsset.*;
import static umonaz.omnibus.asset.projection.QAssetAlias.*;
import static umonaz.omnibus.decoration.domain.model.QHandle.*;
import static umonaz.omnibus.decoration.domain.model.QPaint.*;
import static umonaz.omnibus.decoration.domain.model.QSign.*;
import static umonaz.omnibus.door.domain.model.QCurrentDoorDecoration.*;
import static umonaz.omnibus.door.domain.model.QCurrentSign.*;
import static umonaz.omnibus.door.domain.model.QDoor.*;
import static umonaz.omnibus.relation.domain.model.QRelation.*;
import static umonaz.omnibus.users.domain.model.entity.QUsers.*;
import static umonaz.omnibus.users.projection.QUsersAlias.*;

import com.querydsl.core.group.GroupBy;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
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

    @Override
    public Relation loadById(UUID relationId) {
        return relationRepository.findById(relationId).orElseThrow(RelationNotFoundException::new);
    }

    @Override
    public List<Relation> loadByUserIdAndRelationUserId(UUID userId, UUID relationUserId) {
        return relationRepository.findByUserIdAndRelationUserId(userId, relationUserId);
    }

    @Override
    public Relation loadByIdAndRelationUserId(UUID relationId, UUID relationUserId) {
        return relationRepository
                .findByIdAndRelationUserId(relationId, relationUserId)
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
                        .where(relation.user
                                .id
                                .eq(userId)
                                .and(relation.status.eq(Status.PENDING))
                                .and(relation.dismissed.isFalse()))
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
                        .where(relation.relationUser.id.eq(userId).and(relation.status.eq(Status.PENDING)))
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
                        .leftJoin(currentDoorDecoration.signs, currentSign)
                        .leftJoin(currentSign.sign, sign)
                        .leftJoin(paint.image, qPaintImage)
                        .leftJoin(handle.image, qHandleImage)
                        .leftJoin(sign.image, qSignImage)
                        .leftJoin(users.image, qUserImage)
                        .where(relation.id.in(getRelationIdsWithStatus(pageable, userId)))
                        .transform(GroupBy.groupBy(relation.id, currentDoorDecoration.id)
                                .list(RelationDetailReponse.of(relation, users, currentDoorDecoration, currentSign))),
                pageable,
                jpaQueryFactory
                        .select(relation.count())
                        .from(relation)
                        .where(relation.relationUser.id.eq(userId).and(relation.status.ne(Status.PENDING)))
                        .fetchOne());
    }

    private List<UUID> getRelationIdsWithStatus(final Pageable pageable, final UUID userId) {
        return jpaQueryFactory
                .select(relation.id)
                .from(relation)
                .where(relation.relationUser.id.eq(userId).and(relation.status.ne(Status.PENDING)))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    private List<UUID> getSentRelationIds(final Pageable pageable, final UUID userId) {
        return jpaQueryFactory
                .select(relation.id)
                .from(relation)
                .where(relation.user
                        .id
                        .eq(userId)
                        .and(relation.status.eq(Status.PENDING))
                        .and(relation.dismissed.isFalse()))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    private List<UUID> getReceivedRelationIds(final Pageable pageable, final UUID userId) {
        return jpaQueryFactory
                .select(relation.id)
                .from(relation)
                .where(relation.relationUser.id.eq(userId).and(relation.status.eq(Status.PENDING)))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }
}
