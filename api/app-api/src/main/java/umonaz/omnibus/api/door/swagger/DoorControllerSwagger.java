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
                    + "수락 완료된 인연만 true 입니다. 신청 대기(pending)와 내 문은 false 입니다. "
                    + "doodleImageUrl 은 문에 붙은 낙서 PNG 의 URL 이며, 낙서가 없으면 null 입니다. "
                    + "문 위에 그대로 얹어 그리면 됩니다(투명 영역으로 문 배경이 비칩니다). "
                    + "예전의 doodles[] (스트로크 배열)는 더 이상 내려가지 않습니다. "
                    + "signs[] 의 catalogId 는 카탈로그 표지판 UUID(PATCH /api/mydoor 의 currentSign[].signId 에 넣는 값), "
                    + "name 은 표시 이름이며, 저장된 position · width · aspectRatio 등은 같은 객체에 펼쳐져 내려갑니다. "
                    + "postits 는 이 응답에 담지 않습니다(null). 남의 문에는 「문 주인에게만 공개」인 포스트잇이 섞여 있어, "
                    + "뷰어를 가리지 않는 이 응답에 실으면 비공개 포스트잇의 존재와 자리가 드러납니다. "
                    + "문에 붙은 포스트잇은 GET /api/postIt/by-user/{doorId} 의 active 로 그려 주세요 — "
                    + "보는 사람 기준으로 걸러지고 보관함(archived)도 분리되어 내려갑니다.",
            summary = "ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoor(
            @ValidUUID String doorId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "문을 조회합니다. isInyeon 은 로그인한 사용자와 문 주인이 인연인지 여부이며, "
                    + "수락 완료된 인연만 true 입니다. 신청 대기(pending)와 내 문은 false 입니다. "
                    + "profileImageUrl 은 문 주인의 프로필 이미지 URL 이며, 없으면 null 입니다. "
                    + "currentPaint / currentHandle 은 문 주인이 저장한 값을 그대로 내려주며, "
                    + "꾸미기를 한 번도 저장하지 않은 문에는 생성 시점에 기본 손잡이·페인트가 저장되어 있습니다. "
                    + "카탈로그에서 기본값을 찾지 못한 문만 null 이 될 수 있으니, null 은 「꾸미기 없음」으로 그려 주세요. "
                    + "doodleImageUrl 은 문에 붙은 낙서 PNG 의 URL 이며, 낙서가 없으면 null 입니다. "
                    + "문 위에 그대로 얹어 그리면 됩니다(투명 영역으로 문 배경이 비칩니다). "
                    + "예전의 doodles[] (스트로크 배열)는 더 이상 내려가지 않습니다. "
                    + "signs[] 의 catalogId 는 카탈로그 표지판 UUID(PATCH /api/mydoor 의 currentSign[].signId 에 넣는 값), "
                    + "name 은 표시 이름이며, 저장된 position · width · aspectRatio 등은 같은 객체에 펼쳐져 내려갑니다. "
                    + "postits 는 이 응답에 담지 않습니다(null). 이유와 대체 경로는 GET /api/door/{doorId} 설명과 같습니다.",
            summary = "유저 ID로 문 조회")
    public ApiEntity<DoorResponse> requestFindDoorForUser(
            @ValidUUID String userId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "모든 문을 페이징 조회합니다. 목록 응답의 currentHandle 은 문 주인이 저장한 layout(position/size)을 "
                    + "그대로 포함하므로 카탈로그를 다시 조회하지 않아도 My Door 와 같은 문을 그릴 수 있습니다. "
                    + "signs 도 문마다 위치가 다르므로 position 을 포함합니다. "
                    + "꾸미기를 한 번도 저장하지 않은 문에는 생성 시점에 기본 손잡이·페인트가 저장되어 있습니다. "
                    + "isInyeon 은 로그인한 사용자 기준이며, profileImageUrl · doodleImageUrl · postits 는 목록에 담지 않습니다.",
            summary = "문 페이징 조회")
    public ApiEntity<PageDoorResponse> requestFindDoors(
            @Parameter(description = "요청할 페이지 번호입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 노드의 개수(문의 개수)입니다.") Integer size,
            @Parameter(description = "노드 목록의 정렬 기준입니다. 필수 여부: 선택 (Optional), 기본값: latest") DoorSortBy sort,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
