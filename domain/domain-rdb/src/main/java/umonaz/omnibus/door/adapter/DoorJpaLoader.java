package umonaz.omnibus.door.adapter;

import static umonaz.omnibus.asset.projection.QAssetAlias.*;
import static umonaz.omnibus.decoration.domain.model.QHandle.*;
import static umonaz.omnibus.decoration.domain.model.QPaint.*;
import static umonaz.omnibus.decoration.domain.model.QSign.*;
import static umonaz.omnibus.decoration.domain.model.vo.QHandleVariant.*;
import static umonaz.omnibus.door.domain.model.QCurrentDoorDecoration.*;
import static umonaz.omnibus.door.domain.model.QCurrentSign.*;
import static umonaz.omnibus.door.domain.model.QDoor.*;
import static umonaz.omnibus.users.domain.model.entity.QUsers.*;

import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;
import umonaz.omnibus.door.exception.DoorNotFoundException;
import umonaz.omnibus.door.port.out.DoorLoader;

@Loader
@RequiredArgsConstructor
public class DoorJpaLoader implements DoorLoader {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Door loadById(final UUID doorId) {
        final Door found = jpaQueryFactory
                .selectFrom(door)
                .leftJoin(door.doodleImage, qDoodleImage)
                .fetchJoin()
                .where(door.id.eq(doorId))
                .fetchOne();

        if (Objects.isNull(found)) {
            throw new DoorNotFoundException();
        }
        return found;
    }

    @Override
    public Page<Door> loadWithPageAndSort(Pageable pageable, DoorSortBy doorSortBy) {
        List<UUID> doorIds = getDoorIds(pageable);

        JPAQuery<Door> query = getDefaultQuery(doorIds);

        switch (doorSortBy) {
            case RANDOM:
                query.orderBy(Expressions.numberTemplate(Double.class, "function('rand')")
                        .asc());
                break;

            default:
                query.orderBy(new OrderSpecifier<>(Order.ASC, users.createdAt));
                break;
        }

        return new PageImpl<>(query.fetch(), pageable, getSize());
    }

    private Long getSize() {
        Long size = jpaQueryFactory
                .select(door.count())
                .from(door)
                .innerJoin(door.user, users)
                .fetchOne();

        return Objects.isNull(size) ? 0L : size;
    }

    private JPAQuery<Door> getDefaultQuery(List<UUID> doorIds) {
        return jpaQueryFactory
                .selectFrom(door)
                .leftJoin(door.user, users)
                .fetchJoin()
                .leftJoin(door.currentDoorDecoration, currentDoorDecoration)
                .fetchJoin()
                .leftJoin(currentDoorDecoration.paint, paint)
                .fetchJoin()
                .leftJoin(currentDoorDecoration.handle, handle)
                .fetchJoin()
                .leftJoin(handle.variants, handleVariant)
                .fetchJoin()
                .leftJoin(handleVariant.image, qHandleVariantImage)
                .fetchJoin()
                .leftJoin(currentDoorDecoration.signs, currentSign)
                .fetchJoin()
                .leftJoin(currentSign.sign, sign)
                .fetchJoin()
                .leftJoin(paint.image, qPaintImage)
                .fetchJoin()
                .leftJoin(handle.image, qHandleImage)
                .fetchJoin()
                .leftJoin(sign.image, qSignImage)
                .fetchJoin()
                .where(door.id.in(doorIds));
    }

    private List<UUID> getDoorIds(Pageable pageable) {
        return jpaQueryFactory
                .select(door.id)
                .from(door)
                .innerJoin(door.user, users)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }
}
