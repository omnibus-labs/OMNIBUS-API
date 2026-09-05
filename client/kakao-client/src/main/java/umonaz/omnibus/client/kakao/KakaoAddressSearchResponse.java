package umonaz.omnibus.client.kakao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;
import java.util.Objects;

/**
 * 카카오 로컬 「주소 검색」({@code /v2/local/search/address.json}) 응답.
 *
 * <p>카카오가 내려주는 필드 중 이 서비스가 쓰는 것만 적는다. 나머지는 {@code ignoreUnknown} 이 흘려보내므로, 카카오가 필드를 더해도 매핑이
 * 깨지지 않는다.
 *
 * <p>{@code road_address} 는 <b>자주 {@code null}</b> 이다. 「역삼동」처럼 지번 단위로만 존재하는 검색어가 그렇다. 도로명 쪽만 보고
 * 매핑하면 그런 결과가 통째로 빈 주소가 되므로, 읽는 쪽에서 지번({@code address})으로 되짚어야 한다.
 *
 * <p>이름은 {@code SnakeCaseStrategy} 로 자동 변환하되 행정구역 세 필드만 {@code @JsonProperty} 로 직접 적는다. 카카오는
 * {@code region_1depth_name} 처럼 숫자 앞에도 밑줄을 넣는데, 자동 변환은 숫자를 낱말 경계로 보지 않아
 * {@code region1depth_name} 을 찾다가 조용히 {@code null} 을 담는다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record KakaoAddressSearchResponse(List<Document> documents) {

    public List<Document> documents() {
        return Objects.isNull(documents) ? List.of() : documents;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Document(String addressName, String x, String y, Address address, RoadAddress roadAddress) {}

    /** 지번 주소. 검색 결과에는 거의 항상 채워져 온다. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Address(
            String addressName,
            @JsonProperty("region_1depth_name") String region1depthName,
            @JsonProperty("region_2depth_name") String region2depthName,
            @JsonProperty("region_3depth_name") String region3depthName) {}

    /** 도로명 주소. 지번만 있는 결과에서는 {@code null} 이다. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record RoadAddress(
            String addressName,
            @JsonProperty("region_1depth_name") String region1depthName,
            @JsonProperty("region_2depth_name") String region2depthName,
            @JsonProperty("region_3depth_name") String region3depthName,
            String roadName,
            String mainBuildingNo,
            String subBuildingNo,
            String buildingName) {}
}
