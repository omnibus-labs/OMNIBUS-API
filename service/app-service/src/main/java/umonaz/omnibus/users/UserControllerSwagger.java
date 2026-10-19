package umonaz.omnibus.users;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.users.dto.DeleteUserRequest;
import umonaz.omnibus.users.dto.LockPasswordPatchRequest;
import umonaz.omnibus.users.dto.LockPasswordRequest;
import umonaz.omnibus.users.dto.LockPasswordStatusResponse;
import umonaz.omnibus.users.dto.OnboardRequest;
import umonaz.omnibus.users.dto.OnboardResponse;
import umonaz.omnibus.users.dto.UserMePatchRequest;
import umonaz.omnibus.users.dto.UserMeResponse;
import umonaz.omnibus.users.dto.UserResponse;
import umonaz.omnibus.users.dto.UserSettingsPatchRequest;
import umonaz.omnibus.users.dto.UserSettingsResponse;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "Users", description = "유저 API")
public interface UserControllerSwagger {

    @Operation(description = "모든 사용자를 조회합니다.", summary = "모든 사용자 조회")
    public ApiEntity<List<UserResponse>> requestFindUsers();

    @Operation(description = "특정 사용자를 조회합니다.", summary = "특정 사용자 조회")
    public ApiEntity<UserResponse> requestFindUser(@ValidUUID String userId);

    @Operation(description = "사용자가 문을 선택했을 때, 앞으로 스와이프할 전체 피드의 순서를 받습니다", summary = "피드 순서 조회")
    public ApiEntity<List<UserResponse>> requestFeedUsers(
            @ValidUUID String userId,
            @Min(value = 1, message = "최솟값이 1입니다.") Integer page,
            @Min(value = 1, message = "최솟값이 1입니다.") Integer pageSize);

    @Operation(
            description = "NICE 본인인증 후 최초 1회 도어(Door)와 방(Room)을 생성합니다. "
                    + "회원가입 화면의 동의 4종을 함께 전송해야 하며, 필수 2종(termsAccepted, privacyAccepted)이 true 가 아니거나 "
                    + "대응 버전(termsVersion, privacyVersion)이 비어 있으면 400 으로 거부합니다. "
                    + "선택 2종(marketingConsent, adConsent)은 동의 여부와 무관하게 값 자체가 필수입니다. "
                    + "최초 온보딩 시 동의 이력 4건을 저장하고 선택 동의는 사용자 설정에도 반영합니다. "
                    + "이미 온보딩된 사용자가 재요청하면 동의 검증은 동일하게 수행하되 이력·설정은 갱신하지 않고 기존 도어/방 정보를 그대로 반환합니다. "
                    + "동의 변경은 PATCH /api/users/me/settings 를 사용해 주세요.",
            summary = "회원가입 온보딩 (동의 저장 + 도어/방 생성)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "온보딩 완료 또는 이미 온보딩된 상태"),
        @ApiResponse(responseCode = "400", description = "필수 동의 미충족, 버전 누락, 선택 동의 값 누락, 또는 존재하지 않는 사용자"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<OnboardResponse> requestEnrollUser(
            @Parameter(hidden = true) @LoginToken UUID loginUserId,
            OnboardRequest onboardRequest,
            @Parameter(hidden = true) HttpServletRequest request);

    @Operation(
            description = "현재 로그인한 사용자의 프로필을 조회합니다. 이름, 고유번호, 연락처, 프로필 이미지 URL 을 반환합니다. "
                    + "이름과 연락처는 마스킹하지 않은 실제 값이며, NICE 본인인증으로 검증된 값입니다. "
                    + "프로필 이미지를 설정하지 않았으면 profileImageUrl 은 null 입니다. "
                    + "알림·마케팅·저장 용량은 GET /api/users/me/settings 를 사용해 주세요.",
            summary = "내 프로필 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "존재하지 않는 사용자"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<UserMeResponse> requestFindMyProfile(@Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "현재 로그인한 사용자의 프로필 이미지를 변경하거나 해제합니다. "
                    + "먼저 POST /api/asset/upload 로 이미지를 올린 뒤 응답의 id 를 profileImageAssetId 로 보내주세요. "
                    + "해제하려면 removeProfileImage 를 true 로 보냅니다. 두 필드 중 정확히 하나만 지정해야 합니다. "
                    + "이름(name)과 연락처(phoneNumber)는 이 API 로 수정할 수 없습니다. "
                    + "NICE 본인인증으로 검증된 값이라 NICE 재인증으로만 갱신되며, 전송하면 400 으로 거부합니다. "
                    + "해제·교체로 연결이 끊긴 이전 이미지는 다른 곳(타임라인·비밀·다른 프로필)에서 쓰고 있지 않으면 삭제되고 "
                    + "그만큼 저장 용량이 회수됩니다. 이후 GET /api/users/me/settings 의 usedStorage 가 줄어드니 "
                    + "성공 후 설정을 다시 조회해 주세요. 다른 곳에서 아직 쓰는 이미지는 프로필 연결만 끊고 남겨 둡니다.",
            summary = "내 프로필 이미지 변경·해제")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "변경 완료. 갱신된 프로필을 반환합니다."),
        @ApiResponse(
                responseCode = "400",
                description = "수정 항목 미지정 또는 중복 지정, 허용하지 않는 필드 전송, 잘못된 UUID, 존재하지 않는 에셋, 이미지가 아닌 에셋"),
        @ApiResponse(responseCode = "401", description = "인증 필요"),
        @ApiResponse(responseCode = "403", description = "본인이 업로드하지 않은 에셋")
    })
    public ApiEntity<UserMeResponse> requestPatchMyProfile(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, UserMePatchRequest userMePatchRequest);

    @Operation(
            description = "현재 로그인한 사용자의 설정을 조회합니다. 연락처 검색 허용, 마케팅·광고 동의, 비인연 부고 수신, 앱 진입 잠금, 알림 10종, 저장 용량을 반환합니다. "
                    + "usedStorage 는 삭제되지 않은 업로드 자산의 합계이며, totalStorage 가 비어 있으면 기본값 524288000(500MB)로 응답합니다. "
                    + "알림 10종은 가입 시 전부 true 로 시작하며(신규 가입자 한정), 그 이전에 가입한 사용자는 기존 값을 그대로 유지합니다. "
                    + "requireAppLockOnLaunch 는 앱 진입(로그인·세션 복구) 시 잠금 해제 여부이며 모든 사용자가 true 로 시작합니다. "
                    + "민감 작업(비밀번호 변경·MY ROOM 비밀 설정)의 잠금 해제 검증과는 무관합니다.",
            summary = "내 설정 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "400", description = "존재하지 않는 사용자"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<UserSettingsResponse> requestFindMySettings(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "현재 로그인한 사용자의 설정을 부분 수정합니다. 전달한 필드만 반영되고 나머지는 기존 값이 유지되며, "
                    + "notificationSettings 도 전달한 알림만 변경됩니다. 수정할 필드가 하나도 없으면 400 입니다. "
                    + "marketingConsent / adConsent 는 값이 실제로 바뀔 때만 동의 이력이 기록됩니다. "
                    + "requireAppLockOnLaunch 를 false 로 바꿔도 앱 진입 잠금만 생략되고, 민감 작업의 잠금 해제 검증은 그대로 요구됩니다. "
                    + "응답은 GET /api/users/me/settings 와 동일한 형태의 갱신된 전체 설정입니다.",
            summary = "내 설정 부분 수정")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "수정 성공, 갱신된 전체 설정 반환"),
        @ApiResponse(responseCode = "400", description = "수정할 필드 없음 또는 존재하지 않는 사용자"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<UserSettingsResponse> requestPatchMySettings(
            @Parameter(hidden = true) @LoginToken UUID loginUserId,
            UserSettingsPatchRequest userSettingsPatchRequest,
            @Parameter(hidden = true) HttpServletRequest request);

    @Operation(
            description = "앱 잠금 비밀번호(4자리)를 설정했는지 조회합니다. 가입 직후 최초 설정 화면과 잠금 해제 화면을 가르는 데 씁니다.",
            summary = "내 잠금 비밀번호 설정 여부 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<LockPasswordStatusResponse> requestFindMyLockPassword(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "앱 잠금 비밀번호(숫자 4자리)를 처음 설정합니다. 서버에는 해시로만 저장됩니다. "
                    + "이미 설정한 사용자는 409(USER-LOCK-002)이며, 바꾸려면 PATCH /api/users/me/lock-password 를 씁니다.",
            summary = "잠금 비밀번호 최초 설정")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "설정 성공"),
        @ApiResponse(responseCode = "400", description = "숫자 4자리가 아님"),
        @ApiResponse(responseCode = "401", description = "인증 필요"),
        @ApiResponse(responseCode = "409", description = "USER-LOCK-002 이미 설정함")
    })
    public ApiEntity<Void> requestRegisterLockPassword(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, LockPasswordRequest lockPasswordRequest);

    @Operation(
            description = "민감 작업(비밀번호 변경·MY ROOM 비밀 설정) 전 잠금 해제를 위해 비밀번호를 검증합니다. 성공은 success:true, 실패는 4xx 입니다. "
                    + "연속 5회 틀리면 5분 동안 맞는 비밀번호여도 429(USER-LOCK-004)이며, 성공하면 실패 횟수가 초기화됩니다.",
            summary = "잠금 해제(비밀번호 검증)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "일치"),
        @ApiResponse(responseCode = "400", description = "USER-LOCK-001 비밀번호 불일치 또는 숫자 4자리가 아님"),
        @ApiResponse(responseCode = "401", description = "인증 필요"),
        @ApiResponse(responseCode = "409", description = "USER-LOCK-003 잠금 비밀번호 미설정"),
        @ApiResponse(responseCode = "429", description = "USER-LOCK-004 연속 실패로 잠김")
    })
    public ApiEntity<Void> requestVerifyLockPassword(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, LockPasswordRequest lockPasswordRequest);

    @Operation(
            description = "현재 비밀번호를 확인한 뒤 새 비밀번호로 바꿉니다. 현재 비밀번호 확인은 잠금 해제와 같은 실패 횟수·잠금을 씁니다.",
            summary = "잠금 비밀번호 변경")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "변경 성공"),
        @ApiResponse(responseCode = "400", description = "USER-LOCK-001 현재 비밀번호 불일치 또는 숫자 4자리가 아님"),
        @ApiResponse(responseCode = "401", description = "인증 필요"),
        @ApiResponse(responseCode = "409", description = "USER-LOCK-003 잠금 비밀번호 미설정"),
        @ApiResponse(responseCode = "429", description = "USER-LOCK-004 연속 실패로 잠김")
    })
    public ApiEntity<Void> requestChangeLockPassword(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, LockPasswordPatchRequest lockPasswordPatchRequest);

    @Operation(
            description = "현재 로그인한 사용자의 계정과 모든 데이터를 영구 삭제합니다. 탈퇴 사유(reasonCode)는 필수이며, "
                    + "OTHER 선택 시 상세 사유(reasonDetail)는 5자 이상 입력해야 합니다. 탈퇴 즉시 세션이 무효화됩니다.",
            summary = "회원 탈퇴")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "탈퇴 성공"),
        @ApiResponse(responseCode = "400", description = "탈퇴 사유 누락 또는 상세 사유 검증 실패"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<Void> requestWithdrawUser(
            @Parameter(hidden = true) @LoginToken UUID loginUserId,
            DeleteUserRequest deleteUserRequest,
            HttpServletRequest request);
}
