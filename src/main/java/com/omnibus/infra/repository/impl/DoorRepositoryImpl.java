package com.omnibus.infra.repository.impl;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.omnibus.domain.door.Door;
import com.omnibus.infra.repository.custom.DoorRepositoryQueryDsl;
import com.omnibus.web.rest.door.constant.DoorSortBy;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import com.querydsl.core.types.Order;

import static com.omnibus.domain.door.QDoor.*;
import static com.omnibus.domain.door.current.QCurrentDoorDecoration.*;
import static com.omnibus.domain.door.current.QCurrentSign.*;
import static com.omnibus.domain.door_decoration.QHandle.*;
import static com.omnibus.domain.door_decoration.QPaint.*;
import static com.omnibus.domain.door_decoration.QSign.*;
import static com.omnibus.domain.users.QUsers.*;

import static com.omnibus.infra.repository.alias.QAssetsAlias.*;

@Repository
@RequiredArgsConstructor
public class DoorRepositoryImpl implements DoorRepositoryQueryDsl{

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<Door> findPagingAll(Pageable pageable, DoorSortBy doorSortBy) {
        List<UUID> doorIds = getDoorIds(pageable);

        JPAQuery<Door> query = getDefaultQuery(doorIds);

        switch (doorSortBy) {
            case RANDOM:
                query.orderBy(Expressions.numberTemplate(Double.class, "function('rand')").asc());
                break;

            default:
                query.orderBy(new OrderSpecifier<>(Order.ASC, users.createdAt));
                break;
        }

        return new PageImpl<>(
            query.fetch(),
            pageable,
            getSize()
        );
    }

    private Long getSize(){
        long size =  jpaQueryFactory.select(door.count())
                                    .from(door)
                                    .fetchOne();

        return Objects.isNull(size)? 0L :size;
    }

    private JPAQuery<Door> getDefaultQuery(List<UUID> doorIds){
        return jpaQueryFactory.selectFrom(door)
                              .leftJoin(door.user ,users).fetchJoin()
                              .leftJoin(door.currentDoorDecoration, currentDoorDecoration).fetchJoin()
                              .leftJoin(currentDoorDecoration.paint, paint).fetchJoin()
                              .leftJoin(currentDoorDecoration.handle, handle).fetchJoin()
                              .leftJoin(currentDoorDecoration.signs, currentSign).fetchJoin()
                              .leftJoin(currentSign.sign, sign).fetchJoin()
                              .leftJoin(paint.image, qPaintImage).fetchJoin()
                              .leftJoin(handle.image, qHandleImage).fetchJoin()
                              .leftJoin(sign.image, qSignImage).fetchJoin()
                              .leftJoin(sign.asset, qSignAsset).fetchJoin()
                              .where(door.id.in(doorIds));
    }

    private List<UUID> getDoorIds(Pageable pageable){
        return jpaQueryFactory.select(door.id)
                                .from(door)
                                .offset(pageable.getOffset())
                                .limit(pageable.getPageSize())
                                .fetch();
    }


}
