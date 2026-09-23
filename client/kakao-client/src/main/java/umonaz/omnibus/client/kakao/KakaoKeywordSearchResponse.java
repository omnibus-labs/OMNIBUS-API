package umonaz.omnibus.client.kakao;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;
import java.util.Objects;

/**
 * 카카오 로컬 「키워드 검색」({@code /v2/local/search/keyword.json}) 응답.
 *
 * <p>주소 검색이 못 찾는 「이름」을 받는다. 빈소 입력에 사람이 실제로 치는 말은 「서울성모병원 장례식장」이지 「반포대로 222」가 아닌데, 주소 검색은 이
 * 질의에 <b>빈 배열</b>을 돌려준다. 장소 이름은 주소가 아니기 때문이다.
 *
 * <p>대신 구조화된 행정구역 필드({@code region_1depth_name} 등)가 없다. 주소를 완성된 문자열로만 주므로 시/도·시/군/구·도로명을 따로
 * 쓸 수 없다. 이 결과가 앱 모델의 일부 필드를 비워 두는 이유다.
 *
 * <p>{@code category_name} 을 함께 읽는다. 「가정,생활 &gt; 장례 &gt; 장례식장」처럼 오며, 부르는 쪽이 빈소가 될 수 있는 곳만
 * 남기는 데 쓴다. 이름만 보고는 가릴 수 없다 — 「하나은행365 서울성모병원장례식장」은 ATM 이다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record KakaoKeywordSearchResponse(List<Document> documents) {

    public List<Document> documents() {
        return Objects.isNull(documents) ? List.of() : documents;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Document(
            String placeName, String categoryName, String addressName, String roadAddressName, String x, String y) {}
}
