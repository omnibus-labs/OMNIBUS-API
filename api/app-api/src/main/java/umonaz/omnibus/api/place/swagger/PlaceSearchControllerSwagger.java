package umonaz.omnibus.api.place.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.place.response.PlaceResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "places", description = "빈소 위치 검색 API")
public interface PlaceSearchControllerSwagger {

    @Operation(
            description = "부고 작성 3단계에서 빈소 위치를 고를 때 쓰는 주소 검색입니다. "
                    + "서버가 카카오 로컬 API 를 대신 부르므로 앱은 지도 API 키를 들고 있지 않아도 됩니다. "
                    + "도로명(「테헤란로 123」)과 지번(「역삼동」) 모두로 찾을 수 있습니다. "
                    + "주소로 걸리는 곳이 없으면 장소 이름으로 한 번 더 찾습니다. 「서울성모병원 장례식장」처럼 이름을 친 경우가 여기 걸립니다. "
                    + "이름으로 걸린 결과는 roadAddress·jibunAddress·buildingName·x·y 만 채워지고 "
                    + "sido·sigungu·dongmyun·roadName·buildingNumber 는 null 입니다. 카카오가 그 조각을 따로 주지 않기 때문입니다. "
                    + "검색어가 비었거나 공백뿐이면 400 이 아니라 빈 배열을 내려줍니다. 검색창을 지우는 중인 상태이지 잘못된 요청이 아니기 때문입니다. "
                    + "결과는 최대 15건이며 페이지네이션은 없습니다. "
                    + "buildingName 에는 주소 검색이면 건물명이, 이름 검색이면 장소 이름이 들어갑니다. "
                    + "roadAddress·buildingName 등 대부분의 필드는 null 일 수 있습니다. 지번 단위로만 존재하는 곳에는 도로명이 없습니다. "
                    + "시/도(sido)는 카카오 표기를 그대로 쓰므로 네이버 Geocoding 이 주던 「서울특별시」가 아니라 「서울」로 내려옵니다. "
                    + "사용자당 분당 60회까지 부를 수 있습니다. 넘기면 429(PLACE-002)이며, 검색어가 비어 빈 배열을 받는 요청은 차감하지 않습니다.",
            summary = "빈소 위치(주소) 검색")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공. 걸리는 곳이 없으면 빈 배열"),
        @ApiResponse(responseCode = "400", description = "query 파라미터가 없거나 80자를 넘음"),
        @ApiResponse(responseCode = "401", description = "인증 필요"),
        @ApiResponse(responseCode = "429", description = "PLACE-002 — 분당 호출 한도 초과"),
        @ApiResponse(responseCode = "503", description = "PLACE-001 — 카카오 로컬 API 를 부를 수 없음")
    })
    public ApiEntity<List<PlaceResponse>> requestSearchPlaces(
            @Parameter(description = "검색어. 도로명 주소 또는 지번 주소", example = "테헤란로 123")
                    @Size(max = 80, message = "검색어는 80자 이하여야 합니다.")
                    String query,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
