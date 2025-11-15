package com.omnibus.infrastructure.persistence.impl;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.relation.constant.Status;
import com.omnibus.infrastructure.persistence.custom.RelationRepositoryQueryDsl;
import com.omnibus.presentation.rest.relation.dto.nested.RelationRequestReponse;
import com.omnibus.presentation.rest.relation.dto.response.RelationDetailReponse;
import com.querydsl.core.group.GroupBy;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import static com.omnibus.domain.door.decoration.QHandle.*;
import static com.omnibus.domain.door.decoration.QPaint.*;
import static com.omnibus.domain.door.decoration.QSign.*;
import static com.omnibus.domain.users.QUsers.*;
import static com.omnibus.infrastructure.persistence.alias.QAssetsAlias.*;
import static com.omnibus.infrastructure.persistence.alias.QUsersAlias.*;
import static com.omnibus.domain.assets.QAssets.*;
import static com.omnibus.domain.door.QDoor.*;
import static com.omnibus.domain.door.current.QCurrentDoorDecoration.*;
import static com.omnibus.domain.door.current.QCurrentSign.*;
import static com.omnibus.domain.relation.QRelation.*;

@Repository
@RequiredArgsConstructor
public class RelationRepositoryImpl implements RelationRepositoryQueryDsl{
    
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<RelationRequestReponse> findAllByUserId(Pageable pageable,UUID userId) {
        return new PageImpl<>(
            jpaQueryFactory.selectFrom(relation)
                           .leftJoin(relation.relationUser, qRelationUser)
                           .leftJoin(relation.user, qUser)
                           .leftJoin(qUser.image, assets)
                           .where(relation.id.in(getRelationIds(pageable, userId)))
                           .transform(GroupBy.groupBy(relation.id).list(RelationRequestReponse.of(relation))) ,
            pageable,
            jpaQueryFactory.select(relation.count())
                           .from(relation)
                           .where(relation.relationUser.id.eq(userId))
                           .fetchOne()
        );
    }

    @Override
    public Page<RelationDetailReponse> findAllConCluded(Pageable pageable,final UUID userId) {
        return new PageImpl<>(
           jpaQueryFactory.selectFrom(relation)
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
                          .transform(GroupBy.groupBy(relation.id, currentDoorDecoration.id).list(RelationDetailReponse.of(relation, users,currentDoorDecoration ,currentSign))),
            pageable,
            jpaQueryFactory.select(relation.count())
            .from(relation)
            .where(relation.relationUser.id.eq(userId).and(relation.status.ne(Status.PENDING)))
            .fetchOne()
        );
    }

    private List<UUID> getRelationIdsWithStatus(final Pageable pageable,final UUID userId){
        return jpaQueryFactory.select(relation.id)
                              .from(relation)
                              .where(relation.relationUser.id.eq(userId).and(relation.status.ne(Status.PENDING)))
                              .offset(pageable.getOffset())
                              .limit(pageable.getPageSize())
                              .fetch();
    }

    private List<UUID> getRelationIds(final Pageable pageable,final UUID userId){
        return jpaQueryFactory.select(relation.id)
                              .from(relation)
                              .where(relation.relationUser.id.eq(userId))
                              .offset(pageable.getOffset())
                              .limit(pageable.getPageSize())
                              .fetch();
    }

}
