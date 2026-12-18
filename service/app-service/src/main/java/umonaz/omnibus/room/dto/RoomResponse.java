package umonaz.omnibus.room.dto;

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

    private final String roomId;

    private final String userName;

    private final String userCode;

    private final String profileImageUrl;

    private final VisitPermission visitPermission;

    private final CurrentWallResponse currentWall;

    private final CurrentFloorResponse currentFloor;

    @JsonProperty("props")
    private final List<CurrentPropResponse> currentProps;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Long todayVisitCount;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Long totalVisitCount;

    public static RoomResponse of(final Room room) {
        return of(room, null);
    }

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
