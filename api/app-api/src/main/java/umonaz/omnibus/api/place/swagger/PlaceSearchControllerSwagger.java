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
            description = "부고 작성 3단계에서 빈소 위치를 고를 때 쓰는 검색입니다. "
                    + "서버가 카카오 로컬 API 를 대신 부르므로 앱은 지도 API 키를 들고 있지 않아도 됩니다. "
                    + "결과는 **장례식장만** 내려갑니다. 카페·회사·ATM 같은 곳은 이름에 「장례식장」이 들어 있어도 걸러집니다. "
                    + "화장터·납골당도 조문을 받는 자리가 아니라 제외합니다. "
                    + "검색어에 「장례식장」을 붙이지 않아도 됩니다. 「삼성서울병원」으로 그 병원 장례식장이, "
                    + "「강남구」·「부산」처럼 지역명으로 그 지역 장례식장이 나옵니다. "
                    + "도로명·지번을 쳐도 됩니다. 다만 그 주소 자체가 아니라 그 근처 장례식장이 나옵니다 — 고를 수 있는 빈소는 장례식장이기 때문입니다. "
                    + "검색어가 비었거나 공백뿐이면 400 이 아니라 빈 배열을 내려줍니다. 검색창을 지우는 중인 상태이지 잘못된 요청이 아니기 때문입니다. "
                    + "글자·숫자가 하나도 없는 검색어(「!@#$%」, 이모지)와 한 글자 검색어도 같은 이유로 빈 배열입니다. "
                    + "두 글자부터 검색합니다. "
                    + "결과는 최대 15건이며 페이지네이션은 없습니다. "
                    + "같은 검색어의 결과는 서버가 한 시간 재사용합니다. 장례식장이 새로 생기면 최대 한 시간 뒤에 보입니다. "
                    + "buildingName 에 장례식장 이름이 들어갑니다. 앱이 목록에서 굵게 그리는 자리입니다. "
                    + "sido·sigungu·dongmyun·roadName·buildingNumber 는 **항상 null** 입니다. "
                    + "카카오 장소 검색이 주소를 완성된 문자열로만 주고 시/도·도로명 같은 조각을 따로 주지 않습니다. "
                    + "주소를 잘라 채우지 않는 이유는 「경기 성남시 분당구」처럼 시/군/구가 두 낱말인 주소에서 바로 어긋나기 때문입니다. "
                    + "화면에는 roadAddress(도로명)와 jibunAddress(지번)를 쓰시면 됩니다. "
                    + "다만 roadAddress 는 3% 가량(실측 230곳 중 7곳) 비어 옵니다. 도로명이 부여되지 않은 건물이 있습니다. "
                    + "buildingName·jibunAddress·x·y 는 실측 전수에서 비지 않았으므로, 주소는 roadAddress 가 없으면 "
                    + "jibunAddress 로 그리는 편이 안전합니다. "
                    + "사용자당 분당 60회까지 부를 수 있습니다. 넘기면 429(PLACE-002)이며, 검색어가 비어 빈 배열을 받는 요청은 차감하지 않습니다. "
                    + "카카오 장애 시에도 호출량은 차감됩니다. 실패한 요청을 무한히 재시도하면 장애가 길어지기만 하므로, "
                    + "503 을 받으면 즉시 재시도하지 말고 사용자가 다시 누를 때까지 기다려 주세요. "
                    + "카카오가 응답하지 않으면 1.5초 안에 503 으로 끊습니다.",
            summary = "빈소(장례식장) 검색")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "조회 성공. 걸리는 장례식장이 없으면 빈 배열"),
        @ApiResponse(responseCode = "400", description = "query 파라미터가 없거나 80자를 넘음"),
        @ApiResponse(responseCode = "401", description = "인증 필요"),
        @ApiResponse(responseCode = "429", description = "PLACE-002 — 분당 호출 한도 초과"),
        @ApiResponse(responseCode = "503", description = "PLACE-001 — 카카오 로컬 API 를 부를 수 없음")
    })
    public ApiEntity<List<PlaceResponse>> requestSearchPlaces(
            @Parameter(description = "검색어. 장례식장 이름, 병원 이름, 지역명 모두 가능", example = "삼성서울병원")
                    @Size(max = 80, message = "검색어는 80자 이하여야 합니다.")
                    String query,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
