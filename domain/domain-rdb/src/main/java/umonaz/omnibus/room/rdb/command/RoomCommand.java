package umonaz.omnibus.room.rdb.command;

import java.util.Objects;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.room.rdb.command.param.CurrentFloorParam;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.room.rdb.command.param.CurrentWallParam;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

@Builder
public record RoomCommand(
        CurrentWallParam wallParam,
        CurrentFloorParam floorParam,
        Set<CurrentPropParam> currentPropParams,
        VisitPermission visitPermission) {

    public boolean existsCurrentWall() {
        return Objects.nonNull(wallParam) && Objects.nonNull(wallParam.wallId());
    }

    public boolean existsCurrentFloor() {
        return Objects.nonNull(floorParam) && Objects.nonNull(floorParam.floorId());
    }

    public boolean existsVisitPermission() {
        return Objects.nonNull(visitPermission);
    }

    /**
     * 요청이 소품 목록을 실어 보냈는지 여부. 목록이 비어 있어도 「실어 보냈다」이다.
     *
     * <p>예전에는 propId 가 있는 항목이 하나도 없으면 false 였다. 그래서 소품을 전부 치우고 저장한 요청
     * ({@code "caseProp": []})이 소품을 아예 보내지 않은 부분 수정과 똑같이 취급되어, 저장은 200 으로 끝나는데 방에는
     * 치운 소품이 그대로 남았다. 문 표지판({@code DoorCommand#existsCurrentSignRequest})과 같은 자리다.
     *
     * <p>PATCH 의 부분 수정은 필드를 보내지 않는 것으로 나타낸다. 빈 배열은 「이 목록을 비운다」는 분명한 지시라,
     * 두 가지를 여기서 가른다. {@code null} 인지만 본다.
     */
    public boolean existsCurrentProps() {
        return Objects.nonNull(currentPropParams);
    }
}
