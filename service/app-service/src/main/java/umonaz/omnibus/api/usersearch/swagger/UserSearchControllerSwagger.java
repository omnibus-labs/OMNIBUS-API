package umonaz.omnibus.api.usersearch.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.usersearch.response.UserSearchResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "UserSearch", description = "인연 찾기 검색 API")
public interface UserSearchControllerSwagger {

    @Operation(
            description = "검색어 하나로 다른 사용자를 찾습니다. 이름과 회원가입 고유번호는 부분 일치, 연락처는 완전 일치로 조회합니다. "
                    + "연락처는 대상 사용자가 「연락처 검색 허용」(PATCH /api/users/me/settings 의 allowPhoneSearch)을 켠 경우에만 걸립니다. "
                    + "설정을 끈 사용자도 이름·고유번호로는 그대로 검색됩니다. "
                    + "연락처는 하이픈이 있어도 없어도 되며(010-1234-5678 = 01012345678) 번호 전체를 입력해야 합니다. "
                    + "뒷자리 일부로는 찾을 수 없습니다. "
                    + "결과에는 실명과 이동할 문 ID(doorId)가 포함되며, 응답에 연락처는 넣지 않습니다. "
                    + "본인, 차단했거나 나를 차단한 사용자, 온보딩을 마치지 않아 문이 없는 사용자는 결과에서 빠집니다. "
                    + "정렬은 이름 오름차순이고 최대 20건까지 내려줍니다. 페이지네이션은 없습니다.",
            summary = "사용자 검색 (이름·고유번호·연락처)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공. 걸리는 사용자가 없으면 빈 배열"),
        @ApiResponse(responseCode = "400", description = "검색어가 비었거나 2자 미만 또는 50자 초과"),
        @ApiResponse(responseCode = "401", description = "인증 필요")
    })
    public ApiEntity<List<UserSearchResponse>> requestSearchUsers(
            @Parameter(description = "검색어. 이름 일부, 고유번호 일부, 또는 연락처 전체", example = "홍길동")
                    @NotBlank(message = "검색어를 입력해 주세요.")
                    @Size(min = 2, max = 50, message = "검색어는 2자 이상 50자 이하여야 합니다.")
                    String keyword,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
