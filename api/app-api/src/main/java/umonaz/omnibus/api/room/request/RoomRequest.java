package umonaz.omnibus.api.room.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Builder;
import umonaz.omnibus.api.room.request.nested.CurrentFloorRequest;
import umonaz.omnibus.api.room.request.nested.CurrentPropRequest;
import umonaz.omnibus.api.room.request.nested.CurrentWallRequest;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

@Builder
public record RoomRequest(
        @JsonProperty(value = "caseWall") CurrentWallRequest wallRequest,
        @JsonProperty(value = "caseFloor") CurrentFloorRequest floorRequest,
        @JsonProperty(value = "caseProp") @JsonDeserialize(as = LinkedHashSet.class)
                Set<CurrentPropRequest> currentPropRequests,
        VisitPermission visitPermission) {

    /**
     * 보내지 않은 필드는 커맨드에서도 비워 둔다.
     *
     * <p>PATCH 는 부분 수정이라 벽·바닥·소품 없이 방문 권한만 오는 요청이 정상이다. 예전에는 세 필드를 무조건 변환해 하나라도 빠지면 NPE 가 났고,
     * 사실상 전체 교체만 가능했다.
     */
    public RoomCommand toCommand() {
        return RoomCommand.builder()
                .wallParam(nullOrHandle(wallRequest, CurrentWallRequest::toParam))
                .floorParam(nullOrHandle(floorRequest, CurrentFloorRequest::toParam))
                .currentPropParams(nullOrHandle(currentPropRequests, requests -> requests.stream()
                        .map(CurrentPropRequest::toParam)
                        .collect(Collectors.toSet())))
                .visitPermission(visitPermission)
                .build();
    }

    private static <T, R> R nullOrHandle(final T obj, final Function<? super T, ? extends R> function) {
        if (Objects.isNull(obj)) {
            return null;
        }
        return function.apply(obj);
    }
}
