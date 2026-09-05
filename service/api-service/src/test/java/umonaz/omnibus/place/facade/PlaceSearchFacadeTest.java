package umonaz.omnibus.place.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.client.kakao.KakaoKeywordSearchResponse;
import umonaz.omnibus.client.kakao.KakaoLocalApiException;
import umonaz.omnibus.client.kakao.KakaoLocalClient;
import umonaz.omnibus.place.exception.PlaceSearchRateLimitExceededException;
import umonaz.omnibus.place.exception.PlaceSearchUnavailableException;
import umonaz.omnibus.place.port.out.PlaceSearchCache;
import umonaz.omnibus.place.port.out.PlaceSearchRateLimiter;
import umonaz.omnibus.place.projection.PlaceView;

/**
 * 빈소 검색.
 *
 * <p>고정하려는 것은 「빈소만 남는가」다. 아래 분류 문자열은 지어낸 것이 아니라 2026-09-05 카카오 응답에서 그대로 가져왔다. 빈소 449곳과 그
 * 언저리를 훑어 나온 분류가 이 목록이다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PlaceSearchFacade")
class PlaceSearchFacadeTest {

    private static final String FUNERAL_HALL = "가정,생활 > 장례 > 장례식장";
    private static final String CHARNEL_HOUSE = "가정,생활 > 장례 > 납골당";
    private static final String CREMATORIUM = "가정,생활 > 장례 > 화장터";
    private static final String UNDERTAKER = "가정,생활 > 장례";
    private static final String PET_FUNERAL = "가정,생활 > 반려동물 > 반려동물장례";
    private static final String PARKING_LOT = "교통,수송 > 교통시설 > 주차장";
    private static final String ATM = "금융,보험 > 금융서비스 > 은행 > ATM";
    private static final String FLOWER_SHOP = "가정,생활 > 꽃집,꽃배달";
    private static final String HOSPITAL = "의료,건강 > 병원 > 종합병원";

    @Mock
    private KakaoLocalClient kakaoLocalClient;

    @Mock
    private PlaceSearchRateLimiter placeSearchRateLimiter;

    @Mock
    private PlaceSearchCache placeSearchCache;

    @InjectMocks
    private PlaceSearchFacade placeSearchFacade;

    private final UUID loginUserId = UUID.randomUUID();

    @BeforeEach
    void allowByDefault() {
        lenient().when(placeSearchRateLimiter.tryConsume(any())).thenReturn(true);
        lenient().when(placeSearchCache.find(any())).thenReturn(Optional.empty());
    }

    private static KakaoKeywordSearchResponse response(final KakaoKeywordSearchResponse.Document... documents) {
        return new KakaoKeywordSearchResponse(List.of(documents));
    }

    private static KakaoKeywordSearchResponse.Document document(final String placeName, final String categoryName) {
        return new KakaoKeywordSearchResponse.Document(
                placeName, categoryName, "서울 서초구 반포동 505", "서울 서초구 반포대로 222", "127.005", "37.502");
    }

    private List<String> namesFor(final String query) {
        return placeSearchFacade.search(loginUserId, query).stream()
                .map(PlaceView::buildingName)
                .toList();
    }

    @Nested
    @DisplayName("검색어 처리")
    class Query {

        @Test
        @DisplayName("공백뿐인 검색어는 카카오를 부르지 않고 빈 목록을 준다")
        void doesNotCallKakaoForBlankQuery() {
            assertThat(placeSearchFacade.search(loginUserId, "   ")).isEmpty();
            assertThat(placeSearchFacade.search(loginUserId, "")).isEmpty();
            assertThat(placeSearchFacade.search(loginUserId, null)).isEmpty();

            then(kakaoLocalClient).should(never()).searchKeyword(any());
        }

        @Test
        @DisplayName("글자·숫자가 하나도 없는 검색어는 카카오를 부르지 않는다")
        void doesNotCallKakaoForQueryWithoutLetters() {
            // 「!@#$% 장례식장」으로 나가면 카카오가 앞부분을 무시하고 「장례식장」만 찾아,
            // 아무 글자나 친 사람에게 전국 장례식장 15곳이 떠오른다. 그중 하나가 빈소로 실릴 수 있다.
            assertThat(placeSearchFacade.search(loginUserId, "!@#$%^&*()")).isEmpty();
            assertThat(placeSearchFacade.search(loginUserId, "😀🙏")).isEmpty();
            assertThat(placeSearchFacade.search(loginUserId, "...---...")).isEmpty();

            then(kakaoLocalClient).should(never()).searchKeyword(any());
            then(placeSearchRateLimiter).should(never()).tryConsume(any());
        }

        @Test
        @DisplayName("한 글자 검색어로는 카카오를 부르지 않는다")
        void doesNotCallKakaoForSingleCharacterQuery() {
            // 실측에서 한 글자 검색어 여덟 개 중 여섯 개가 0건이었다. 앱은 첫 글자에서도 요청을 보낸다.
            assertThat(placeSearchFacade.search(loginUserId, "삼")).isEmpty();
            assertThat(placeSearchFacade.search(loginUserId, "서")).isEmpty();
            assertThat(placeSearchFacade.search(loginUserId, " 성 ")).isEmpty();

            then(kakaoLocalClient).should(never()).searchKeyword(any());
            then(placeSearchRateLimiter).should(never()).tryConsume(any());
        }

        @Test
        @DisplayName("두 글자부터 검색한다")
        void callsKakaoFromTwoCharacters() {
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response());

            placeSearchFacade.search(loginUserId, "삼성");

            then(kakaoLocalClient).should().searchKeyword("삼성 장례식장");
        }

        @Test
        @DisplayName("한글·영문·숫자가 하나라도 있으면 검색한다")
        void callsKakaoWhenQueryHasAnyLetterOrDigit() {
            // 문자를 열거해 허용하면 빠뜨린 문자가 곧 검색이 되지 않는 사용자가 된다.
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response());

            placeSearchFacade.search(loginUserId, "!!!서울!!!");
            placeSearchFacade.search(loginUserId, "SNUH");
            placeSearchFacade.search(loginUserId, "06133");

            then(kakaoLocalClient).should(times(3)).searchKeyword(any());
        }

        @Test
        @DisplayName("걸리는 장례식장이 없으면 빈 목록을 준다")
        void respondsEmptyWhenNothingFound() {
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response());

            assertThat(placeSearchFacade.search(loginUserId, "없는장례식장zzzz")).isEmpty();
        }

        @Test
        @DisplayName("앞뒤 공백을 걷어내고 검색한다")
        void trimsQuery() {
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response());

            placeSearchFacade.search(loginUserId, "  삼성서울병원  ");

            then(kakaoLocalClient).should().searchKeyword("삼성서울병원 장례식장");
        }
    }

    @Nested
    @DisplayName("검색어 보강")
    class QueryAugmentation {

        @Test
        @DisplayName("「장례」가 없는 검색어에는 「장례식장」을 붙여 묻는다")
        void appendsFuneralHallKeyword() {
            // 「삼성서울병원」 그대로 물으면 카카오는 병원 832곳을 주고 장례식장은 한 곳도 주지 않는다.
            assertThat(PlaceSearchFacade.toFuneralHallQuery("삼성서울병원")).isEqualTo("삼성서울병원 장례식장");
            assertThat(PlaceSearchFacade.toFuneralHallQuery("부산")).isEqualTo("부산 장례식장");
            assertThat(PlaceSearchFacade.toFuneralHallQuery("테헤란로 123")).isEqualTo("테헤란로 123 장례식장");
        }

        @Test
        @DisplayName("「장례」가 이미 있는 검색어에는 붙이지 않는다")
        void keepsQueryThatAlreadyMentionsFuneral() {
            // 「서울성모장례식장 장례식장」으로 물으면 걸리는 곳이 오히려 줄었다.
            assertThat(PlaceSearchFacade.toFuneralHallQuery("서울성모장례식장")).isEqualTo("서울성모장례식장");
            assertThat(PlaceSearchFacade.toFuneralHallQuery("서울성모병원 장례식장")).isEqualTo("서울성모병원 장례식장");
            assertThat(PlaceSearchFacade.toFuneralHallQuery("복지장례문화원")).isEqualTo("복지장례문화원");
        }
    }

    @Nested
    @DisplayName("빈소만 남기기")
    class FuneralHallOnly {

        @Test
        @DisplayName("이름이 「장례식장」으로 끝나지 않아도 분류가 장례식장이면 남긴다")
        void keepsFuneralHallsWithOtherNames() {
            // 수집한 빈소 449곳 중 10% 는 이름에 「장례식장」이 없다. 이름으로 걸렀다면 통째로 사라졌을 곳들이다.
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(
                            document("계명대학교 동산병원 백합원", FUNERAL_HALL),
                            document("대구상례원", FUNERAL_HALL),
                            document("울산영락원", FUNERAL_HALL),
                            document("위미의례회관", FUNERAL_HALL),
                            document("계산성당 연도실", FUNERAL_HALL),
                            document("복지장례문화원", FUNERAL_HALL)));

            assertThat(namesFor("동산병원"))
                    .containsExactly("계명대학교 동산병원 백합원", "대구상례원", "울산영락원", "위미의례회관", "계산성당 연도실", "복지장례문화원");
        }

        @Test
        @DisplayName("이름에 「장례식장」이 들어가도 분류가 다르면 뺀다")
        void dropsNonFuneralPlacesNamedLikeOne() {
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(
                            document("서울성모장례식장", FUNERAL_HALL),
                            document("한중프라임장례식장 주차장", PARKING_LOT),
                            document("하나은행365 서울성모병원장례식장", ATM),
                            document("삼성서울병원 장례식장 근조화환", FLOWER_SHOP),
                            document("펫포유 반려동물장례식장", PET_FUNERAL)));

            assertThat(namesFor("서울성모병원")).containsExactly("서울성모장례식장");
        }

        @Test
        @DisplayName("같은 장례 분류라도 납골당·화장터·장의사는 뺀다")
        void dropsOtherFuneralCategories() {
            // 유골을 모시거나 태우는 자리이지 조문을 받는 자리가 아니다.
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(
                            document("시민장례식장", FUNERAL_HALL),
                            document("유토피아추모관", CHARNEL_HOUSE),
                            document("서울추모공원", CREMATORIUM),
                            document("형제장의사", UNDERTAKER)));

            assertThat(namesFor("추모")).containsExactly("시민장례식장");
        }

        @Test
        @DisplayName("병원은 남기지 않는다")
        void dropsHospitals() {
            // 「삼성서울병원」과 「삼성서울병원 장례식장」은 다른 자리다. 병원을 빈소로 고르면 조문객이 엉뚱한 곳으로 간다.
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(document("삼성서울병원", HOSPITAL), document("삼성서울병원 장례식장", FUNERAL_HALL)));

            assertThat(namesFor("삼성서울병원")).containsExactly("삼성서울병원 장례식장");
        }

        @Test
        @DisplayName("카카오가 분류 단계를 더 쪼개도 장례식장 아래면 남긴다")
        void keepsDeeperFuneralHallCategories() {
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(document("가상 병원장례식장", FUNERAL_HALL + " > 병원장례식장")));

            assertThat(namesFor("가상")).containsExactly("가상 병원장례식장");
        }

        @Test
        @DisplayName("분류가 비어 있으면 뺀다")
        void dropsDocumentWithoutCategory() {
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(document("분류 없는 곳", null), document("시민장례식장", FUNERAL_HALL)));

            assertThat(namesFor("시민")).containsExactly("시민장례식장");
        }
    }

    @Nested
    @DisplayName("결과 변환")
    class Mapping {

        @Test
        @DisplayName("장소 이름·주소·좌표를 앱 모델에 맞춰 채운다")
        void mapsDocument() {
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(new KakaoKeywordSearchResponse.Document(
                            "서울성모장례식장",
                            FUNERAL_HALL,
                            "서울 서초구 반포동 505",
                            "서울 서초구 반포대로 222",
                            "127.00576775147866",
                            "37.50235037210789")));

            final PlaceView place =
                    placeSearchFacade.search(loginUserId, "서울성모병원").getFirst();

            assertThat(place.buildingName()).isEqualTo("서울성모장례식장");
            assertThat(place.roadAddress()).isEqualTo("서울 서초구 반포대로 222");
            assertThat(place.jibunAddress()).isEqualTo("서울 서초구 반포동 505");
            assertThat(place.x()).isEqualTo("127.00576775147866");
            assertThat(place.y()).isEqualTo("37.50235037210789");
        }

        @Test
        @DisplayName("행정구역·도로명·건물번호는 지어내지 않고 비워 둔다")
        void leavesRegionFieldsEmpty() {
            // 「서울 서초구 반포동 505」를 잘라 채울 수도 있지만 「경기 성남시 분당구」에서 바로 어긋난다.
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response(document("서울성모장례식장", FUNERAL_HALL)));

            final PlaceView place =
                    placeSearchFacade.search(loginUserId, "서울성모병원").getFirst();

            assertThat(place.sido()).isNull();
            assertThat(place.sigungu()).isNull();
            assertThat(place.dongmyun()).isNull();
            assertThat(place.roadName()).isNull();
            assertThat(place.buildingNumber()).isNull();
        }

        @Test
        @DisplayName("카카오가 빈 문자열로 준 값은 null 로 바꾼다")
        void convertsEmptyStringToNull() {
            // 그대로 내보내면 앱의 null 검사에 걸리지 않아 도로명 자리에 빈칸 한 줄이 그려진다.
            given(kakaoLocalClient.searchKeyword(any()))
                    .willReturn(response(new KakaoKeywordSearchResponse.Document(
                            "시민장례식장", FUNERAL_HALL, "서울 강남구 역삼동 1", "", "127.0", "37.5")));

            assertThat(placeSearchFacade.search(loginUserId, "시민").getFirst().roadAddress())
                    .isNull();
        }
    }

    @Nested
    @DisplayName("호출량 제한")
    class RateLimit {

        @Test
        @DisplayName("한도를 넘긴 사용자는 PLACE-002 로 막고 카카오까지 가지 않는다")
        void rejectsOverLimit() {
            given(placeSearchRateLimiter.tryConsume(loginUserId)).willReturn(false);

            assertThatThrownBy(() -> placeSearchFacade.search(loginUserId, "삼성서울병원"))
                    .isInstanceOf(PlaceSearchRateLimitExceededException.class);

            then(kakaoLocalClient).should(never()).searchKeyword(any());
        }

        @Test
        @DisplayName("검색어가 비어 카카오를 부르지 않는 요청은 한도를 깎지 않는다")
        void doesNotConsumeForBlankQuery() {
            // 깎으면 검색어를 지웠다 다시 치는 것만으로 남은 횟수가 줄어든다.
            placeSearchFacade.search(loginUserId, "   ");

            then(placeSearchRateLimiter).should(never()).tryConsume(any());
        }

        @Test
        @DisplayName("검색 한 번에 한 번만 차감한다")
        void consumesOncePerSearch() {
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response(document("시민장례식장", FUNERAL_HALL)));

            placeSearchFacade.search(loginUserId, "시민");

            then(placeSearchRateLimiter).should().tryConsume(loginUserId);
        }
    }

    @Nested
    @DisplayName("결과 보관")
    class Caching {

        @Test
        @DisplayName("보관해 둔 답이 있으면 카카오를 부르지 않는다")
        void servesFromCache() {
            given(placeSearchCache.find("삼성서울병원"))
                    .willReturn(Optional.of(List.of(new PlaceView(
                            "서울 강남구 일원로 81",
                            "서울 강남구 일원동 50",
                            "삼성서울병원 장례식장",
                            null,
                            null,
                            null,
                            null,
                            null,
                            "127.089",
                            "37.489"))));

            assertThat(namesFor("삼성서울병원")).containsExactly("삼성서울병원 장례식장");

            then(kakaoLocalClient).should(never()).searchKeyword(any());
        }

        @Test
        @DisplayName("보관분을 써도 호출량은 차감한다")
        void consumesEvenOnCacheHit() {
            // 순서를 뒤집으면 같은 검색어를 반복하는 것만으로 한도를 무한히 피할 수 있다.
            given(placeSearchCache.find(any())).willReturn(Optional.of(List.of()));

            placeSearchFacade.search(loginUserId, "삼성서울병원");

            then(placeSearchRateLimiter).should().tryConsume(loginUserId);
        }

        @Test
        @DisplayName("카카오에서 받아 온 답을 보관한다")
        void storesFreshResult() {
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response(document("삼성서울병원 장례식장", FUNERAL_HALL)));

            placeSearchFacade.search(loginUserId, "  삼성서울병원  ");

            // 앞뒤 공백을 걷어낸 검색어로 보관해야 「삼성서울병원 」이 따로 쌓이지 않는다.
            then(placeSearchCache).should().put(eq("삼성서울병원"), anyList());
        }

        @Test
        @DisplayName("걸리는 곳이 없다는 답도 보관한다")
        void storesEmptyResult() {
            // 오타나 엉뚱한 검색어가 반복될 때도 카카오까지 가지 않게 한다.
            given(kakaoLocalClient.searchKeyword(any())).willReturn(response());

            placeSearchFacade.search(loginUserId, "없는장례식장zzzz");

            then(placeSearchCache).should().put("없는장례식장zzzz", List.of());
        }

        @Test
        @DisplayName("카카오가 실패하면 보관하지 않는다")
        void doesNotStoreFailure() {
            // 장애를 한 시간 동안 되풀이해 보여 주게 된다.
            willThrow(new KakaoLocalApiException("kakao local api call failed"))
                    .given(kakaoLocalClient)
                    .searchKeyword(any());

            assertThatThrownBy(() -> placeSearchFacade.search(loginUserId, "삼성서울병원"))
                    .isInstanceOf(PlaceSearchUnavailableException.class);

            then(placeSearchCache).should(never()).put(any(), any());
        }
    }

    @Nested
    @DisplayName("카카오 장애")
    class Failure {

        @Test
        @DisplayName("카카오를 부를 수 없으면 PLACE-001 로 바꿔 던진다")
        void translatesClientFailure() {
            willThrow(new KakaoLocalApiException("kakao local api responded 500 INTERNAL_SERVER_ERROR"))
                    .given(kakaoLocalClient)
                    .searchKeyword(any());

            assertThatThrownBy(() -> placeSearchFacade.search(loginUserId, "삼성서울병원"))
                    .isInstanceOf(PlaceSearchUnavailableException.class);
        }

        @Test
        @DisplayName("카카오가 준 상태·본문은 예외 메시지에 싣지 않는다")
        void doesNotLeakUpstreamDetail() {
            willThrow(new KakaoLocalApiException("kakao local api responded 401 UNAUTHORIZED"))
                    .given(kakaoLocalClient)
                    .searchKeyword(any());

            assertThatThrownBy(() -> placeSearchFacade.search(loginUserId, "삼성서울병원"))
                    .hasMessage("주소 검색에 실패했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }
}
