package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.api.door.response.door.PageDoorResponse;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "door", description = "문 API")
public interface DoorControllerSwagger {

    @Operation(description = "문을 조회합니다.", summary = "ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoor(@ValidUUID  String doorId);

    @Operation(description = "문을 조회합니다.", summary = "유저 ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoorForUser(@ValidUUID String userId);

    @Operation(description = "모든 문을 페이징 조회합니다.", summary = "문 페이징 조회")
    public ApiEntity<PageDoorResponse> requestFindDoors(  
        @Parameter(description = "요청할 페이지 번호입니다.")
        Integer page,
        @Parameter(description = "한 페이지에 표시할 노드의 개수(문의 개수)입니다.")
        Integer size,
        @Parameter(description = "노드 목록의 정렬 기준입니다. 필수 여부: 선택 (Optional), 기본값: latest")
        DoorSortBy sort);
}
