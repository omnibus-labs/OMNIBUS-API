package umonaz.omnibus.api.userblock.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.userblock.request.UserBlockRequest;
import umonaz.omnibus.api.userblock.response.BlockedUserResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "user-blocks", description = "사용자 차단 API")
public interface UserBlockControllerSwagger {

    @Operation(
            description = "로그인 사용자가 차단한 사람 목록을 최근 차단 순으로 내려준다."
                    + " 설정 > 차단 목록 화면이 쓰며, 각 항목에서 해제 API 로 이어진다."
                    + " 「나를 차단한 사람」은 내려주지 않는다.",
            summary = "차단한 사용자 목록 조회")
    public ApiEntity<List<BlockedUserResponse>> requestFindBlockedUsers(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "대상 사용자를 차단한다. 피드 > 더보기 > 「차단하기」가 호출한다."
                    + " 이미 차단한 상대면 새로 저장하지 않고 같은 응답을 돌려주므로, 앱은 재시도·중복 탭을 따로 처리하지 않아도 된다."
                    + " 자기 자신은 차단할 수 없고(USER-BLOCK-002), 없는 사용자는 USER-003 으로 막는다.",
            summary = "사용자 차단")
    public ApiEntity<BlockedUserResponse> requestBlockUser(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, UserBlockRequest userBlockRequest);

    @Operation(
            description = "차단을 해제한다." + " 차단 관계가 없어도 성공으로 응답한다. 해제의 결과는 「차단되어 있지 않다」이고 그 상태는 이미 만족하기 때문이다.",
            summary = "차단 해제")
    public ApiEntity<Void> requestUnblockUser(
            @ValidUUID String blockedUserId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
