package umonaz.omnibus.api.room.request;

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
import umonaz.omnibus.api.room.request.nested.CurrentFloorRequest;
import umonaz.omnibus.api.room.request.nested.CurrentPropRequest;
import umonaz.omnibus.api.room.request.nested.CurrentWallRequest;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;

/**
 * 방 꾸미기 저장 요청.
 *
 * <p>중첩 필드의 {@code @Valid} 는 {@code wallId} · {@code floorId} · {@code propId} 검증을 실제로 돌게 한다.
 * {@code PATCH /api/mydoor} 와 같은 이유다 — 없으면 형식이 틀린 아이디가 그대로 지나가 500 이 된다.
 */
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

    /**
     * 한 요청에 담을 수 있는 소품 수.
     *
     * <p>같은 소품이 한 방에 두 번 놓일 수 없어({@code current_prop} 의 (prop_id, current_interior_id) 유일 제약) 실제
     * 상한은 카탈로그의 소품 종수(지금 7)다. 카탈로그가 늘어도 걸리지 않을 만큼만 여유를 둔다.
     *
     * <p>상한이 필요한 이유는 저장이 아니라 검증에 있다. {@code @ExistInterior} 가 소품 아이디마다 카탈로그를 한 번씩 조회하므로,
     * 목록 길이가 그대로 요청 하나가 만드는 질의 수가 된다.
     */
    private static final int MAX_PROPS = 50;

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
