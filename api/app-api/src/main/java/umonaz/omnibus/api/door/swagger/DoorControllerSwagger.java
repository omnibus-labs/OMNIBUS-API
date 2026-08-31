package umonaz.omnibus.api.door.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.door.response.door.DoorResponse;
import umonaz.omnibus.api.door.response.door.PageDoorResponse;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "door", description = "문 API")
public interface DoorControllerSwagger {

    @Operation(
            description = "문을 조회합니다. isInyeon 은 로그인한 사용자와 문 주인이 인연인지 여부이며, "
                    + "수락 완료된 인연만 true 입니다. 신청 대기(pending)와 내 문은 false 입니다.",
            summary = "ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoor(
            @ValidUUID String doorId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "문을 조회합니다. isInyeon 은 로그인한 사용자와 문 주인이 인연인지 여부이며, "
                    + "수락 완료된 인연만 true 입니다. 신청 대기(pending)와 내 문은 false 입니다. "
                    + "profileImageUrl 은 문 주인의 프로필 이미지 URL 이며, 없으면 null 입니다.",
            summary = "유저 ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoorForUser(
            @ValidUUID String userId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "모든 문을 페이징 조회합니다. 목록 응답의 currentHandle 은 id 와 imageUrl 만 포함합니다. "
                    + "손잡이는 종류마다 위치·크기가 고정이므로 position/size 는 GET /api/doors/decoration 카탈로그에서 "
                    + "currentHandle.id 로 조회해 주세요. signs 는 문마다 위치가 다르므로 기존대로 position 을 포함합니다. "
                    + "isInyeon 은 로그인한 사용자 기준이며, profileImageUrl 은 목록에 담지 않습니다.",
            summary = "문 페이징 조회")
    public ApiEntity<PageDoorResponse> requestFindDoors(
            @Parameter(description = "요청할 페이지 번호입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수(문의 개수)입니다.") Integer size,
            @Parameter(description = "노드 목록의 정렬 기준입니다. 필수 여부: 선택 (Optional), 기본값: latest") DoorSortBy sort,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
