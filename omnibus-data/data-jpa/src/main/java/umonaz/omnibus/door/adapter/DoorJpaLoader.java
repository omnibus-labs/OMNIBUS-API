package umonaz.omnibus.door.adapter;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.door.rdb.core.constant.DoorSortBy;
import umonaz.omnibus.door.rdb.entity.Door;
import umonaz.omnibus.door.rdb.port.out.DoorLoader;
import static umonaz.omnibus.asset.projection.QAssetAlias.*;
import static umonaz.omnibus.door.rdb.entity.QDoor.*;
import static umonaz.omnibus.door.rdb.entity.current.QCurrentDoorDecoration.*;
import static umonaz.omnibus.door.rdb.entity.current.QCurrentSign.*;
import static umonaz.omnibus.door.rdb.entity.decoration.QHandle.*;
import static umonaz.omnibus.door.rdb.entity.decoration.QPaint.*;
import static umonaz.omnibus.users.domain.model.entity.QUsers.*;


@Loader
@RequiredArgsConstructor
public class DoorJpaLoader implements DoorLoader {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Page<Door> loadWithPageAndSort(Pageable pageable, DoorSortBy doorSortBy) {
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
                              .leftJoin(paint.image, qPaintImage).fetchJoin()
                              .leftJoin(handle.image, qHandleImage).fetchJoin()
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
