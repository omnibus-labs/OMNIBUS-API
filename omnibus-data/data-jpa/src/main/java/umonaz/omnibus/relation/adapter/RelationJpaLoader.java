package umonaz.omnibus.relation.adapter;

import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.querydsl.core.group.GroupBy;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.relation.rdb.core.constant.Status;
import umonaz.omnibus.relation.rdb.port.out.RelationLoader;
import umonaz.omnibus.relation.rdb.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.rdb.projection.relation.RelationRequestReponse;
import static umonaz.omnibus.door.rdb.entity.decoration.QHandle.*;
import static umonaz.omnibus.door.rdb.entity.decoration.QPaint.*;
import static umonaz.omnibus.door.rdb.entity.decoration.QSign.*;
import static umonaz.omnibus.users.domain.model.entity.QUsers.*;
import static umonaz.omnibus.users.projection.QUsersAlias.*;
import static umonaz.omnibus.asset.projection.QAssetAlias.*;
import static umonaz.omnibus.asset.domain.model.QAsset.*;
import static umonaz.omnibus.door.rdb.entity.QDoor.*;
import static umonaz.omnibus.door.rdb.entity.current.QCurrentDoorDecoration.*;
import static umonaz.omnibus.door.rdb.entity.current.QCurrentSign.*;
import static umonaz.omnibus.relation.rdb.entity.QRelation.*;

@Loader
@RequiredArgsConstructor
public class RelationJpaLoader implements RelationLoader{

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<RelationRequestReponse> loadByUserId(Pageable pageable, UUID userId) {
        return new PageImpl<>(
            jpaQueryFactory.selectFrom(relation)
                           .leftJoin(relation.relationUser, qRelationUser)
                           .leftJoin(relation.user, qUser)
                           .leftJoin(qUser.image, asset)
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
    public Page<RelationDetailReponse> loadByUserIdWithDetails(Pageable pageable, UUID userId) {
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
