package umonaz.omnibus.api.timeline.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.timeline.request.TimeLineFavoriteRequest;
import umonaz.omnibus.api.timeline.request.TimeLineOrderRequest;
import umonaz.omnibus.api.timeline.request.TimeLineRequest;
import umonaz.omnibus.api.timeline.response.TimeLineResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.support.LoginUser;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "timeLine", description = "인생연혁 API")
public interface TimeLineControllerSwagger {

    @Operation(description = "모든 인생연혁을 조회합니다.", summary = "모든 인생연혁 조회")
    public ApiEntity<List<TimeLineResponse>> requestFindAllTimeLines(@Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "즐겨찾기로 설정된 인생연혁을 조회합니다.", summary = "모든 인생연혁 조회(즐겨찾기)")
    public ApiEntity<List<TimeLineResponse>> requestFindAllFavoriteTimeLines(
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "모든 인생연혁을 ORDER를 기준으로 정렬하여 조회합니다.", summary = "모든 인생연혁 정렬 조회(ORDER)")
    public ApiEntity<List<TimeLineResponse>> requestFindAllOrderSorted(
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "인생연혁을 생성합니다.", summary = "인생연혁 생성")
    public ApiEntity<TimeLineResponse> requestCreateTimeLine(
            TimeLineRequest timeLineRequest, @Parameter(hidden = true) @LoginUser Users user);

    @Operation(description = "인생연혁을 수정합니다.", summary = "인생연혁 수정")
    public ApiEntity<TimeLineResponse> requestUpdateTimeLine(
            @ValidUUID final String id,
            TimeLineRequest timeLineRequest,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "인생연혁 순서를 변경합니다.", summary = "인생연혁 순서 변경")
    public ApiEntity<List<TimeLineResponse>> requestUpdateTimeLines(
            TimeLineOrderRequest timeLineOrderRequest, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "즐겨찾기로 등록된 인생연혁 순서를 변경합니다.", summary = "인생연혁 순서 변경(즐겨찾기)")
    public ApiEntity<List<TimeLineResponse>> requestUpdateFavoriteTimeLines(
            TimeLineFavoriteRequest timeLineFavoriteRequest, @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "인생연혁을 패치합니다.", summary = "인생연혁 패치")
    public ApiEntity<TimeLineResponse> requestPatchTimeLine(
            @ValidUUID final String id,
            TimeLineRequest timeLineRequest,
            @Parameter(hidden = true) @LoginToken UUID userId);

    @Operation(description = "인생연혁을 삭제합니다.", summary = "인생연혁 삭제")
    public ApiEntity<String> requestDeleteTimeLine(
            @ValidUUID final String id, @Parameter(hidden = true) @LoginToken UUID userIdUuid);
}
