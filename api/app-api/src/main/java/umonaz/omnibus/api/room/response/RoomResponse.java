package umonaz.omnibus.api.room.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;

@Getter
@RequiredArgsConstructor
@Builder
public final class RoomResponse {

    /** 방 식별자. 아직 방을 만들지 않은 사용자를 조회하면 비어 있다. */
    private final String roomId;

    private final String userName;

    private final String userCode;

    private final String profileImageUrl;

    /** 방문 권한. 이 방에 누가 들어올 수 있는지 결정한다. */
    private final VisitPermission visitPermission;

    private final CurrentWallResponse currentWall;

    private final CurrentFloorResponse currentFloor;

    @JsonProperty("props")
    private final List<CurrentPropResponse> currentProps;

    /**
     * 오늘 이 방을 본 사람 수(KST). 같은 사람이 같은 날 몇 번 들어와도 한 번이고, 주인 자신의 방문은 세지 않는다.
     *
     * <p>주인이 자기 방을 조회할 때만 실린다. 남의 방 조회 응답에서는 빠진다.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Long todayVisitCount;

    /** 누적 조회수. 오늘과 같은 규칙을 전 기간에 적용한 값이라 언제나 {@link #todayVisitCount} 보다 크거나 같다. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Long totalVisitCount;

    /** 남의 방 조회. 주인의 조회수는 싣지 않는다. */
    public static RoomResponse of(final Room room) {
        return of(room, null);
    }

    /** 주인이 보는 자기 방. 슬라이드 메뉴의 Today / Total 이 함께 실린다. */
    public static RoomResponse of(final Room room, final RoomVisitCount visitCount) {
        return RoomResponse.builder()
                .roomId(nullOrHandle(room.getId(), (id) -> id.toString()))
                .userName(room.getUser().getName())
                .userCode(room.getUser().getUserCode())
                .profileImageUrl(nullOrHandle(room.getUser().getImage(), (image) -> image.getFullURI()))
                .visitPermission(room.getVisitPermission())
                .currentWall(nullOrHandle(
                        room.getCurrentInterior(),
                        (currentInterior) -> nullOrHandle(
                                currentInterior.getWall(),
                                (wall) -> CurrentWallResponse.of(wall, currentInterior.getCurrentWallSetting()))))
                .currentFloor(nullOrHandle(
                        room.getCurrentInterior(),
                        (currentInterior) -> nullOrHandle(
                                currentInterior.getFloor(),
                                (floor) -> CurrentFloorResponse.of(floor, currentInterior.getCurrentFloorSetting()))))
                .currentProps(nullOrHandle(
                        room.getCurrentInterior(),
                        (currentInterior) -> CurrentPropResponse.of(currentInterior.getCurrentProps())))
                .todayVisitCount(nullOrHandle(visitCount, RoomVisitCount::todayVisitCount))
                .totalVisitCount(nullOrHandle(visitCount, RoomVisitCount::totalVisitCount))
                .build();
    }

    private static <T, R> R nullOrHandle(T obj, Function<? super T, ? extends R> function) {
        if (Objects.isNull(obj)) {
            return null;
        }

        return function.apply(obj);
    }
}
