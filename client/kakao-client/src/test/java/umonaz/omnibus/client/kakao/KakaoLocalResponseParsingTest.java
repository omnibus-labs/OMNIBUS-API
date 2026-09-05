package umonaz.omnibus.client.kakao;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 카카오 응답을 실제 본문 그대로 읽어 매핑을 고정한다.
 *
 * <p>여기서 잡고 싶은 것은 「필드 이름이 어긋나 조용히 {@code null} 이 담기는 것」이다. 이름이 틀려도 파싱은 성공하고 값만 비어, 컴파일도 통과하고
 * 예외도 나지 않은 채 앱 화면에서만 빈칸으로 드러난다. 본문은 2026-09-05 기준 실제 응답을 줄인 것이다.
 */
@DisplayName("카카오 로컬 응답 매핑")
class KakaoLocalResponseParsingTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String ADDRESS_SEARCH_BODY =
            """
            {"documents":[{"address":{"address_name":"서울 강남구 역삼동 648-23","b_code":"1168010100",
            "main_address_no":"648","mountain_yn":"N","region_1depth_name":"서울","region_2depth_name":"강남구",
            "region_3depth_h_name":"역삼1동","region_3depth_name":"역삼동","sub_address_no":"23",
            "x":"127.031393491745","y":"37.4995539438207"},
            "address_name":"서울 강남구 테헤란로 123","address_type":"ROAD_ADDR",
            "road_address":{"address_name":"서울 강남구 테헤란로 123","building_name":"여삼빌딩",
            "main_building_no":"123","region_1depth_name":"서울","region_2depth_name":"강남구",
            "region_3depth_name":"역삼동","road_name":"테헤란로","sub_building_no":"","underground_yn":"N",
            "x":"127.031393491745","y":"37.4995539438207","zone_no":"06133"},
            "x":"127.031393491745","y":"37.4995539438207"}],
            "meta":{"is_end":true,"pageable_count":1,"total_count":1}}
            """;

    private static final String JIBUN_ONLY_BODY =
            """
            {"documents":[{"address":{"address_name":"서울 강남구 역삼동","b_code":"1168010100",
            "main_address_no":"","mountain_yn":"N","region_1depth_name":"서울","region_2depth_name":"강남구",
            "region_3depth_h_name":"","region_3depth_name":"역삼동","sub_address_no":"",
            "x":"127.03306536185","y":"37.4953666908087"},
            "address_name":"서울 강남구 역삼동","address_type":"REGION","road_address":null,
            "x":"127.03306536185","y":"37.4953666908087"}],
            "meta":{"is_end":false,"pageable_count":3,"total_count":3}}
            """;

    private static final String KEYWORD_SEARCH_BODY =
            """
            {"documents":[{"address_name":"서울 서초구 반포동 505","category_group_code":"",
            "category_name":"가정,생활 > 장례 > 장례식장","distance":"","id":"17572350","phone":"02-2258-5940",
            "place_name":"서울성모장례식장","place_url":"http://place.map.kakao.com/17572350",
            "road_address_name":"서울 서초구 반포대로 222","x":"127.00576775147866","y":"37.50235037210789"}],
            "meta":{"is_end":false,"pageable_count":8,"total_count":8}}
            """;

    @Test
    @DisplayName("주소 검색 - 도로명·지번·건물명·좌표를 모두 읽는다")
    void readsAddressSearchDocument() throws Exception {
        final KakaoAddressSearchResponse.Document document = objectMapper
                .readValue(ADDRESS_SEARCH_BODY, KakaoAddressSearchResponse.class)
                .documents()
                .getFirst();

        assertThat(document.roadAddress().addressName()).isEqualTo("서울 강남구 테헤란로 123");
        assertThat(document.roadAddress().buildingName()).isEqualTo("여삼빌딩");
        assertThat(document.roadAddress().roadName()).isEqualTo("테헤란로");
        assertThat(document.roadAddress().mainBuildingNo()).isEqualTo("123");
        assertThat(document.roadAddress().subBuildingNo()).isEmpty();
        assertThat(document.address().addressName()).isEqualTo("서울 강남구 역삼동 648-23");
        assertThat(document.x()).isEqualTo("127.031393491745");
        assertThat(document.y()).isEqualTo("37.4995539438207");
    }

    @Test
    @DisplayName("주소 검색 - 행정구역 필드는 숫자 앞 밑줄까지 그대로 맞춰 읽는다")
    void readsRegionFields() throws Exception {
        // region_1depth_name 을 자동 변환에 맡기면 region1depth_name 을 찾다가 null 이 담긴다.
        final KakaoAddressSearchResponse.Document document = objectMapper
                .readValue(ADDRESS_SEARCH_BODY, KakaoAddressSearchResponse.class)
                .documents()
                .getFirst();

        assertThat(document.roadAddress().region1depthName()).isEqualTo("서울");
        assertThat(document.roadAddress().region2depthName()).isEqualTo("강남구");
        assertThat(document.roadAddress().region3depthName()).isEqualTo("역삼동");
        assertThat(document.address().region1depthName()).isEqualTo("서울");
        assertThat(document.address().region2depthName()).isEqualTo("강남구");
        assertThat(document.address().region3depthName()).isEqualTo("역삼동");
    }

    @Test
    @DisplayName("주소 검색 - 지번만 있는 결과는 road_address 가 null 이다")
    void readsJibunOnlyDocument() throws Exception {
        final KakaoAddressSearchResponse.Document document = objectMapper
                .readValue(JIBUN_ONLY_BODY, KakaoAddressSearchResponse.class)
                .documents()
                .getFirst();

        assertThat(document.roadAddress()).isNull();
        assertThat(document.address().addressName()).isEqualTo("서울 강남구 역삼동");
    }

    @Test
    @DisplayName("키워드 검색 - 장소명과 도로명 주소를 읽는다")
    void readsKeywordSearchDocument() throws Exception {
        final KakaoKeywordSearchResponse.Document document = objectMapper
                .readValue(KEYWORD_SEARCH_BODY, KakaoKeywordSearchResponse.class)
                .documents()
                .getFirst();

        assertThat(document.placeName()).isEqualTo("서울성모장례식장");
        assertThat(document.roadAddressName()).isEqualTo("서울 서초구 반포대로 222");
        assertThat(document.addressName()).isEqualTo("서울 서초구 반포동 505");
        assertThat(document.x()).isEqualTo("127.00576775147866");
    }

    @Test
    @DisplayName("documents 가 없는 응답도 빈 목록으로 읽는다")
    void readsMissingDocumentsAsEmpty() throws Exception {
        assertThat(objectMapper
                        .readValue("{\"meta\":{\"total_count\":0}}", KakaoAddressSearchResponse.class)
                        .documents())
                .isEmpty();
        assertThat(objectMapper
                        .readValue("{\"meta\":{\"total_count\":0}}", KakaoKeywordSearchResponse.class)
                        .documents())
                .isEmpty();
    }
}
