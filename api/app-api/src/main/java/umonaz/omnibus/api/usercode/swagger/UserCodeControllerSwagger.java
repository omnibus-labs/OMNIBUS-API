package umonaz.omnibus.api.usercode.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.usercode.request.UserCodeConfirmRequest;
import umonaz.omnibus.api.usercode.request.UserCodePreviewRequest;
import umonaz.omnibus.api.usercode.response.UserCodeAvailabilityResponse;
import umonaz.omnibus.api.usercode.response.UserCodeConfirmResponse;
import umonaz.omnibus.api.usercode.response.UserCodePreviewResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "SignUp UserCode", description = "회원가입 고유번호 API")
public interface UserCodeControllerSwagger {

    @Operation(
            description = "고유번호를 하나 배정하고 10분간 예약(hold)합니다. \"생성하기\"와 \"다시 생성하기\"가 같은 엔드포인트를 씁니다. "
                    + "prefix 는 영문 2~10자이며 서버에서 대문자로 정규화합니다. "
                    + "suffix 는 1~9999 중 아직 확정되지 않았고 다른 사용자가 예약 중이지도 않은 값에서 균등 무작위로 뽑으며, "
                    + "응답에는 항상 4자리 zero-padding 문자열(0001~9999)로 담깁니다. "
                    + "다시 생성하기에서는 현재 화면의 suffix 를 excludeSuffixes 에, 직전 holdId 를 holdId 에 담아 보내면 "
                    + "기존 예약을 해제한 뒤 다른 번호를 배정합니다. holdId 를 보내지 않으면 직전 예약은 TTL 이 다할 때까지 남습니다. "
                    + "remainingCount 는 확정된 번호만 세며 예약 중인 번호는 빼지 않습니다.",
            summary = "고유번호 미리보기 (생성하기 / 다시 생성하기)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "배정 성공. userCode 와 holdId, 만료 시각을 반환"),
        @ApiResponse(responseCode = "400", description = "USERCODE-001 prefix 형식 오류 / USERCODE-002 suffix 형식 오류"),
        @ApiResponse(
                responseCode = "409",
                description = "USERCODE-003 해당 prefix 의 9999개가 모두 사용·예약 중 / USERCODE-004 이미 고유번호가 확정된 사용자"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<UserCodePreviewResponse> requestPreviewUserCode(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, UserCodePreviewRequest userCodePreviewRequest);

    @Operation(
            description = "미리보기에서 받은 예약을 확정해 고유번호를 영구 저장합니다. "
                    + "holdId 의 소유자가 요청자와 같고, userCode 가 예약된 번호와 정확히 일치할 때만 확정됩니다. "
                    + "최종 유일성은 user_code 유니크 제약이 보장하므로, 확정 직전에 다른 사용자가 같은 번호를 가져간 경우 USERCODE-007 이 됩니다. "
                    + "확정 후에는 GET /api/users/me 와 문·방 조회 응답의 userCode 로 바로 노출됩니다.",
            summary = "고유번호 확정")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "확정 성공"),
        @ApiResponse(responseCode = "400", description = "USERCODE-002 고유번호 형식 오류 또는 holdId 형식 오류"),
        @ApiResponse(
                responseCode = "409",
                description = "USERCODE-005 예약 만료 / USERCODE-006 예약 불일치 / USERCODE-007 확정 경합에서 밀림 / "
                        + "USERCODE-004 이미 고유번호가 확정된 사용자"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<UserCodeConfirmResponse> requestConfirmUserCode(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, UserCodeConfirmRequest userCodeConfirmRequest);

    @Operation(
            description = "prefix 에 남은 고유번호가 있는지만 확인합니다. 예약을 만들지 않으므로 입력 중 안내에 쓸 수 있습니다. "
                    + "remainingCount 는 확정된 번호만 세며 예약 중인 번호는 빼지 않습니다.",
            summary = "prefix 가용성 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "USERCODE-001 prefix 형식 오류"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<UserCodeAvailabilityResponse> requestFindAvailability(String prefix);
}
