package umonaz.omnibus.api.room.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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

    public static RoomResponse of(final Room room) {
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
                .build();
    }

    private static <T, R> R nullOrHandle(T obj, Function<? super T, ? extends R> function) {
        if (Objects.isNull(obj)) {
            return null;
        }

        return function.apply(obj);
    }
}
