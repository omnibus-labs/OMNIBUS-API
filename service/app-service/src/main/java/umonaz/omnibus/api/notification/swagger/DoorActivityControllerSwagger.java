package umonaz.omnibus.api.notification.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import umonaz.omnibus.api.notification.response.DoorActivitiesResponse;
import umonaz.omnibus.api.notification.response.UnreadCountResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "door-activities", description = "알림 페이지 > 활동 탭 > 포스트잇·낙서 알림함 API")
public interface DoorActivityControllerSwagger {

    @Operation(
            description = "다른 사용자가 내 문에 남긴 포스트잇·낙서 알림을 최근 순으로 내려준다."
                    + " 내가 내 문에 남긴 것은 처음부터 알림으로 만들지 않으므로 목록에 없다."
                    + " 알림함에서 지운 알림과, 내가 차단한 사용자가 남긴 알림은 빠진다."
                    + " 차단은 저장 시점이 아니라 이 조회 시점에 본다 — 알림을 받은 뒤에 차단하는 경우가 있어서다."
                    + " activityType 이 relatedId 가 무엇인지 정한다(NEW_POSTIT → 포스트잇 ID,"
                    + " NEW_DOODLE → 낙서 이미지 asset ID). 포스트잇 완전 삭제나 낙서 교체로 대상이 먼저"
                    + " 사라질 수 있으므로 딥링크 실패를 허용하고 문 화면으로 대체한다."
                    + " pagination.unreadCount 가 MyDoor 뱃지에 쓰는 미읽음 수이며,"
                    + " pagination.totalElements(목록 전체 건수)와는 다른 값이다."
                    + " 노크 알림과 달리 기한이 없다. 문에 남은 흔적은 만료되지 않는다.",
            summary = "문 활동 알림 목록 조회")
    public ApiEntity<DoorActivitiesResponse> requestFindReceivedDoorActivities(
            @Parameter(description = "요청할 페이지 번호입니다.") @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Parameter(description = "한 페이지에 표시할 개수입니다. 기본 20, 최대 100.")
                    @Min(value = 1, message = "최솟값이 1입니다.")
                    @Max(value = 100, message = "최댓값이 100입니다.")
                    Integer pageSize,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "MyDoor AppBar 뱃지에 쓰는 미읽음 알림 수. 목록 조회와 같은 조건으로 센다 —"
                    + " 지운 알림과 차단한 사용자의 알림은 세지 않는다. 목록에 없는 알림이 뱃지에만 남으면"
                    + " 사용자가 뱃지를 지울 방법이 없어지기 때문이다."
                    + " 목록을 이미 받아 왔다면 응답의 pagination.unreadCount 와 같은 값이라 따로 부르지 않아도 된다.",
            summary = "문 활동 미읽음 수 조회")
    public ApiEntity<UnreadCountResponse> requestCountUnreadDoorActivities(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "포스트잇·낙서 세그먼트에 들어올 때 부르는 일괄 읽음 처리. 아직 읽지 않은 알림을 모두 읽음으로 바꾼다."
                    + " 호출 뒤 미읽음 수는 0 이므로 응답 본문 없이 성공만 내려준다."
                    + " 차단한 사용자의 알림도 함께 읽음으로 바꾼다 — 목록에서 이미 가려져 열어 볼 방법이 없는데"
                    + " 미읽음으로 남기면 차단을 푼 순간 오래된 뱃지가 되살아난다."
                    + " 여러 번 불러도 결과가 같다.",
            summary = "문 활동 알림 일괄 읽음")
    public ApiEntity<Void> requestReadAllDoorActivities(@Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "알림 하나를 알림함에서 지운다. 알림만 사라지고 문에 붙은 포스트잇이나 낙서는 그대로 남는다."
                    + " 내 알림이 아니거나 없는 알림이면 NOTIFICATION-001(404) 이다."
                    + " 남의 알림에도 같은 코드를 내려준다 — 「내 것이 아니다」와 「없다」를 가르면 ID 를 바꿔 넣어 보는"
                    + " 것만으로 남의 알림이 존재하는지 알 수 있게 된다."
                    + " 이미 지운 알림에 다시 불러도 성공한다.",
            summary = "문 활동 알림 삭제")
    public ApiEntity<Void> requestDismissDoorActivity(
            @ValidUUID String activityNotificationId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
