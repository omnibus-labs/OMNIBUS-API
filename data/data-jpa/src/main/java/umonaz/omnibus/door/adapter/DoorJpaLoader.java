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

    /**
     * 목록 응답에 실리는 문 주인·장식을 이미지까지 함께 읽는다.
     *
     * <p>표찰 이미지({@code sign.image})가 빠지면 표찰을 하나라도 붙인 문이 목록에 들어온 순간 500 이 난다. {@code DoorResponse} 는
     * 컨트롤러에서 조립되는데 {@code open-in-view} 가 꺼져 있어 그 시점엔 세션이 이미 닫혀 있다. 표찰을 붙이지 않은 문은 그냥 지나가고, 페이지에 한 건만
     * 섞여도 페이지 전체가 함께 터진다.
     *
     * <p>{@code CurrentSign.sign} 은 EAGER 라 조인 없이도 채워지지만, 그 {@code Sign} 의 이미지는 LAZY 라 여기서 함께 읽어야 한다.
     *
     * <p>손잡이 variant 도 함께 읽는다. 응답이 페인트 색에 맞는 손잡이 이미지를 고르므로 빠지면 같은 자리에서 터진다. 손잡이 하나당 색이 셋이라 문 행이 그만큼
     * 늘지만, 카탈로그가 커지는 값이 아니고 한 페이지가 쓰는 손잡이 종류는 몇 개뿐이다.
     */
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

    /**
     * 페이지에 실을 문 id. 주인(users)이 있는 문만 센다.
     *
     * <p>문과 주인은 {@code users.door_id} 쪽에 FK 가 있어, 어느 사용자도 가리키지 않는 문 행(고아 문)이 남을 수 있다. 그런 문은
     * 주인 이름·인연 여부를 그릴 수 없는데, 목록에 한 건만 섞여도 응답 조립에서 NPE 가 나 Universe 페이지 전체가 500 이 된다. 개수
     * ({@link #getSize})도 같은 조건으로 세야 페이지 수가 실제 노드와 어긋나지 않는다.
     */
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
