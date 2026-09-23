package umonaz.omnibus.api.room.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.room.request.RoomRequest;
import umonaz.omnibus.api.room.response.RoomResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "myRoom", description = "내 방 API")
public interface MyRoomControllerSwagger {

    @Operation(
            description = "현재 로그인한 사용자의 방에 대한 모든 정보를 조회한다. 방문 권한(visitPermission)이 함께 내려간다."
                    + " 아직 방이 없으면 이 조회가 방을 만들며, 기본값은 PRIVATE_ONLY(나만 보기)다."
                    + " 조회수(todayVisitCount / totalVisitCount)도 함께 내려간다. 주인 자신이 조회할 때만 실리고,"
                    + " 남의 방 조회(GET /api/rooms/{targetUserId})에서는 빠지므로 클라이언트는 없으면 0 으로 보면 된다."
                    + " 집계 규칙은 다음과 같다."
                    + " (1) 1회 방문은 타인이 GET /api/rooms/{targetUserId} 로 방 데이터를 받아 간 순간이다."
                    + " 손잡이만 눌러 본 entry-eligibility 조회와 권한에 막힌 403 은 세지 않는다."
                    + " (2) 같은 방문자가 같은 날짜에 몇 번 들어와도 그 날짜에는 1회다."
                    + " (3) 「오늘」의 기준은 KST(Asia/Seoul) 자정이며, 노크의 무료 1회 초기화와 같은 기준이다."
                    + " (4) 주인 자신의 방문은 세지 않는다."
                    + " (5) totalVisitCount 는 같은 규칙을 전 기간에 적용한 누적이라 언제나 todayVisitCount 이상이다."
                    + " (6) 집계는 실시간이라 방문이 기록되면 다음 조회에 바로 반영된다. 방문이 없으면 0 이다.",
            summary = "현재 로그인한 사용자 방 조회")
    public ApiEntity<RoomResponse> requestFindMyRoom(@Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(
            description = "현재 로그인한 사용자 방을 부분 수정한다. 보낸 필드만 반영되므로 방문 권한만 바꾸려면 visitPermission 하나만 보내면 된다."
                    + " visitPermission: OPEN_TO_ALL(모두 개방) / INYEON_ONLY(인연에게만) / PRIVATE_ONLY(나만 보기, 기본값)"
                    + " 응답은 GET /api/myRoom 과 같은 모양이라 조회수도 함께 실린다. 저장 응답으로 화면 상태를 덮어써도"
                    + " Today / Total 이 0 으로 리셋되지 않는다."
                    + " caseWall.settings / caseFloor.settings 중 카탈로그가 정하는 값(themeIndex, floorPatternIndex,"
                    + " aspectRatio, name, floorType)은 보내더라도 wallId·floorId 를 보고 서버가 다시 채운다."
                    + " 벽·바닥에는 사용자가 고르는 값이 없어, 보내 온 값을 남기면 고른 항목과 어긋난 설정이 저장되기 때문이다."
                    + " 그 밖의 키는 보낸 대로 남는다."
                    + " caseProp.settings 는 서버가 뜻을 읽지 않고 그대로 저장했다가 조회에서 돌려주지만 크기는 제한된다."
                    + " 소품 하나당 값 64개 · 중첩 4단계 · 문자열 256자까지이며, caseProp 배열은 50개까지다."
                    + " 넘으면 400 이다. 앱이 실제로 보내는 설정(name, selectedColorName, colorIndex, isFlipped,"
                    + " position)은 여유 안에 있어 영향이 없다.",
            summary = "현재 로그인한 사용자 방 패치")
    public ApiEntity<RoomResponse> requestPatchMyRoom(
            RoomRequest roomRequest, @Parameter(hidden = true) @LoginToken UUID userId);
}
