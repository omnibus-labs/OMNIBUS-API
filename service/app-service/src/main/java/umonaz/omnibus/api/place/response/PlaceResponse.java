package umonaz.omnibus.api.place.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.place.projection.PlaceView;

/**
 * 빈소 위치 검색 결과 한 곳.
 *
 * <p>필드 이름과 구성은 앱이 네이버 Geocoding 을 직접 부르던 시절의 {@code Place} 모델 그대로다. 서버로 옮기는 것이 이번 변경의 전부이므로
 * 앱의 파싱 코드가 손대지 않아도 되게 맞춰 둔다.
 *
 * <p>도로명 주소를 뺀 대부분이 {@code null} 로 내려올 수 있다. 「역삼동」처럼 지번만 있는 곳에는 도로명·건물번호가 없다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class PlaceResponse {

    @Schema(description = "전체 도로명 주소. 지번만 있는 곳이면 null", example = "서울 강남구 테헤란로 123", nullable = true)
    private final String roadAddress;

    @Schema(description = "전체 지번 주소", example = "서울 강남구 역삼동 648-23", nullable = true)
    private final String jibunAddress;

    @Schema(description = "건물명. 이름이 없는 건물이면 null", example = "여삼빌딩", nullable = true)
    private final String buildingName;

    @Schema(description = "동/면", example = "역삼동", nullable = true)
    private final String dongmyun;

    @Schema(description = "도로명", example = "테헤란로", nullable = true)
    private final String roadName;

    @Schema(description = "건물 번호. 부번이 있으면 123-4 처럼 붙는다", example = "123", nullable = true)
    private final String buildingNumber;

    @Schema(description = "시/도. 카카오 표기를 그대로 쓰므로 「서울특별시」가 아니라 「서울」이다", example = "서울", nullable = true)
    private final String sido;

    @Schema(description = "시/군/구", example = "강남구", nullable = true)
    private final String sigungu;

    @Schema(description = "경도", example = "127.031393491745")
    private final String x;

    @Schema(description = "위도", example = "37.4995539438207")
    private final String y;

    public static PlaceResponse of(final PlaceView placeView) {
        return PlaceResponse.builder()
                .roadAddress(placeView.roadAddress())
                .jibunAddress(placeView.jibunAddress())
                .buildingName(placeView.buildingName())
                .dongmyun(placeView.dongmyun())
                .roadName(placeView.roadName())
                .buildingNumber(placeView.buildingNumber())
                .sido(placeView.sido())
                .sigungu(placeView.sigungu())
                .x(placeView.x())
                .y(placeView.y())
                .build();
    }
}
