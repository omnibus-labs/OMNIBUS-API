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
 *
 * <p>{@code category_name} 을 특히 본다. 이 값 하나로 빈소와 빈소가 아닌 곳이 갈리므로, 읽히지 않으면 목록에서 장례식장이 통째로 사라지거나
 * ATM 과 주차장이 빈소로 올라온다.
 */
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
        // 이 값이 읽히지 않으면 ATM 이 빈소 목록에 올라간다.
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
