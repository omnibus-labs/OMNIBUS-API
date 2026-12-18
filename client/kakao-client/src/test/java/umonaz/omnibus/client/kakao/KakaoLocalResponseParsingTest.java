package umonaz.omnibus.client.kakao;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("카카오 로컬 응답 매핑")
class KakaoLocalResponseParsingTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String FUNERAL_HALL_BODY =
            """
            {"documents":[{"address_name":"서울 서초구 반포동 505","category_group_code":"",
            "category_name":"가정,생활 > 장례 > 장례식장","distance":"","id":"17572350","phone":"02-2258-5940",
            "place_name":"서울성모장례식장","place_url":"http://place.map.kakao.com/17572350",
            "road_address_name":"서울 서초구 반포대로 222","x":"127.00576775147866","y":"37.50235037210789"}],
            "meta":{"is_end":false,"pageable_count":8,"total_count":8}}
            """;

    private static final String ATM_BODY =
            """
            {"documents":[{"address_name":"서울 서초구 반포동 505","category_group_code":"BK9",
            "category_name":"금융,보험 > 금융서비스 > 은행 > ATM","distance":"","id":"1",
            "place_name":"하나은행365 서울성모병원장례식장","place_url":"http://place.map.kakao.com/1",
            "road_address_name":"서울 서초구 반포대로 222","x":"127.0","y":"37.5"}],
            "meta":{"is_end":true,"pageable_count":1,"total_count":1}}
            """;

    @Test
    @DisplayName("장소 이름·분류·도로명·지번·좌표를 모두 읽는다")
    void readsKeywordSearchDocument() {
        final KakaoKeywordSearchResponse.Document document = read(FUNERAL_HALL_BODY);

        assertThat(document.placeName()).isEqualTo("서울성모장례식장");
        assertThat(document.categoryName()).isEqualTo("가정,생활 > 장례 > 장례식장");
        assertThat(document.roadAddressName()).isEqualTo("서울 서초구 반포대로 222");
        assertThat(document.addressName()).isEqualTo("서울 서초구 반포동 505");
        assertThat(document.x()).isEqualTo("127.00576775147866");
        assertThat(document.y()).isEqualTo("37.50235037210789");
    }

    @Test
    @DisplayName("이름이 장례식장 같아도 분류는 제 값으로 읽는다")
    void readsCategoryOfPlaceNamedLikeFuneralHall() {
        assertThat(read(ATM_BODY).categoryName()).isEqualTo("금융,보험 > 금융서비스 > 은행 > ATM");
    }

    @Test
    @DisplayName("documents 가 없는 응답도 빈 목록으로 읽는다")
    void readsMissingDocumentsAsEmpty() throws Exception {
        assertThat(objectMapper
                        .readValue("{\"meta\":{\"total_count\":0}}", KakaoKeywordSearchResponse.class)
                        .documents())
                .isEmpty();
    }

    private KakaoKeywordSearchResponse.Document read(final String body) {
        try {
            return objectMapper
                    .readValue(body, KakaoKeywordSearchResponse.class)
                    .documents()
                    .getFirst();
        } catch (final Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
