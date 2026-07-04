package umonaz.omnibus.api.users.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.users.response.UserResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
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

    @Operation(description = "현재 로그인한 사용자의 계정과 모든 데이터를 영구 삭제합니다. 탈퇴 즉시 세션이 무효화됩니다.", summary = "회원 탈퇴")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "탈퇴 성공"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<Void> requestWithdrawUser(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, HttpServletRequest request);
}
