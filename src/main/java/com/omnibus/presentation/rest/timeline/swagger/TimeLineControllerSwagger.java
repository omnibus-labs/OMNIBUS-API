package com.omnibus.presentation.rest.timeline.swagger;

import java.util.List;

import com.omnibus.core.dto.ApiEntity;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineFavoriteRequest;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineOrderRequest;
import com.omnibus.presentation.rest.timeline.dto.request.TimeLineRequest;
import com.omnibus.presentation.rest.timeline.dto.response.TimeLineResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "timeLine", description = "인생연혁 API")
public interface TimeLineControllerSwagger {

    @Operation(description = "모든 인생연혁을 조회합니다.", summary = "모든 인생연혁 조회")
    public ApiEntity<List<TimeLineResponse>> requestFindAllTimeLines();

    @Operation(description = "즐겨찾기로 설정된 인생연혁을 조회합니다.", summary = "모든 인생연혁 조회(즐겨찾기)")
    public ApiEntity<List<TimeLineResponse>> requestFindAllFavoriteTimeLines();

    @Operation(description = "모든 인생연혁을 ORDER를 기준으로 정렬하여 조회합니다.", summary = "모든 인생연혁 정렬 조회(ORDER)")
    public ApiEntity<List<TimeLineResponse>> requestFindAllOrderSorted();

    @Operation(description = "임의의 인생연혁 더미데이터를 만듭니다.", summary = "인생연혁 더미데이터 생성")
    public ApiEntity<TimeLineResponse> requestCreateDummyTimeLine();

    @Operation(description = "인생연혁을 생성합니다.", summary = "인생연혁 생성")
    public ApiEntity<TimeLineResponse> requestCreateTimeLine(TimeLineRequest timeLineRequest);

    @Operation(description = "인생연혁을 수정합니다.", summary = "인생연혁 수정")
    public ApiEntity<TimeLineResponse> requestUpdateTimeLine( final String id, TimeLineRequest timeLineRequest);

    @Operation(description = "인생연혁 순서를 변경합니다.", summary = "인생연혁 순서 변경")
    public ApiEntity<List<TimeLineResponse>> requestUpdateTimeLines(TimeLineOrderRequest timeLineOrderRequest);

    @Operation(description = "즐겨찾기로 등록된 인생연혁 순서를 변경합니다.", summary = "인생연혁 순서 변경(즐겨찾기)")
    public ApiEntity<List<TimeLineResponse>> requestUpdateFavoriteTimeLines(TimeLineFavoriteRequest timeLineFavoriteRequest);

    @Operation(description = "인생연혁을 패치합니다.", summary = "인생연혁 패치")
    public ApiEntity<TimeLineResponse> requestPatchTimeLine(final String id,TimeLineRequest timeLineRequest);

    @Operation(description = "인생연혁을 삭제합니다.", summary = "인생연혁 삭제")
    public ApiEntity<String> requestDeleteTimeLine(final String id);

    @Operation(description = "인생연혁을 전부 삭제합니다.", summary = "인생연혁 전부 삭제")
    public ApiEntity<String> requestDeleteTimeLines();
}
