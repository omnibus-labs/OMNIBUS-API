package umonaz.omnibus.room.dto;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Builder;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

@Builder
public record RoomRequest(
        @Valid @JsonProperty(value = "caseWall") CurrentWallRequest wallRequest,
        @Valid @JsonProperty(value = "caseFloor") CurrentFloorRequest floorRequest,
        @Valid
                @Size(
                        max = MAX_PROPS,
                        message = "한 번에 놓을 수 있는 소품은 " + MAX_PROPS + "개까지입니다",
                        groups = {Create.class, Update.class, Patch.class})
                @JsonProperty(value = "caseProp")
                @JsonDeserialize(as = LinkedHashSet.class)
                Set<CurrentPropRequest> currentPropRequests,
        VisitPermission visitPermission) {

    private static final int MAX_PROPS = 50;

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
