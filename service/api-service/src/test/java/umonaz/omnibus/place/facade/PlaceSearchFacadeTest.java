package umonaz.omnibus.place.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.client.kakao.KakaoAddressSearchResponse;
import umonaz.omnibus.client.kakao.KakaoLocalApiException;
import umonaz.omnibus.client.kakao.KakaoLocalClient;
import umonaz.omnibus.place.exception.PlaceSearchUnavailableException;
import umonaz.omnibus.place.projection.PlaceView;

@ExtendWith(MockitoExtension.class)
@DisplayName("PlaceSearchFacade")
class PlaceSearchFacadeTest {

    @Mock
    private KakaoLocalClient kakaoLocalClient;

    @InjectMocks
    private PlaceSearchFacade placeSearchFacade;

    private static KakaoAddressSearchResponse addressResponse(final KakaoAddressSearchResponse.Document... documents) {
        return new KakaoAddressSearchResponse(List.of(documents));
    }

    /** 「테헤란로 123」 검색 결과. 도로명·지번이 모두 있는 흔한 모양이다. */
    private static KakaoAddressSearchResponse.Document roadDocument() {
        return new KakaoAddressSearchResponse.Document(
                "서울 강남구 테헤란로 123",
                "127.031393491745",
                "37.4995539438207",
                new KakaoAddressSearchResponse.Address("서울 강남구 역삼동 648-23", "서울", "강남구", "역삼동"),
                new KakaoAddressSearchResponse.RoadAddress(
                        "서울 강남구 테헤란로 123", "서울", "강남구", "역삼동", "테헤란로", "123", "", "여삼빌딩"));
    }

    /** 「역삼동」 검색 결과. 지번 단위로만 있어 road_address 가 통째로 null 이다. */
    private static KakaoAddressSearchResponse.Document jibunOnlyDocument() {
        return new KakaoAddressSearchResponse.Document(
                "서울 강남구 역삼동",
                "127.03306536185",
                "37.4953666908087",
                new KakaoAddressSearchResponse.Address("서울 강남구 역삼동", "서울", "강남구", "역삼동"),
                null);
    }

    @Nested
    @DisplayName("검색어 처리")
    class Query {

        @Test
        @DisplayName("공백뿐인 검색어는 카카오를 부르지 않고 빈 목록을 준다")
        void doesNotCallKakaoForBlankQuery() {
            assertThat(placeSearchFacade.search("   ")).isEmpty();
            assertThat(placeSearchFacade.search("")).isEmpty();
            assertThat(placeSearchFacade.search(null)).isEmpty();

            then(kakaoLocalClient).should(never()).searchAddress(any());
        }

        @Test
        @DisplayName("앞뒤 공백을 걷어내고 검색한다")
        void trimsQuery() {
            given(kakaoLocalClient.searchAddress("테헤란로 123")).willReturn(addressResponse());

            placeSearchFacade.search("  테헤란로 123  ");

            then(kakaoLocalClient).should().searchAddress("테헤란로 123");
        }

        @Test
        @DisplayName("걸리는 곳이 없으면 빈 목록을 준다")
        void respondsEmptyWhenNothingFound() {
            given(kakaoLocalClient.searchAddress(any())).willReturn(addressResponse());

            assertThat(placeSearchFacade.search("없는주소")).isEmpty();
        }
    }

    @Nested
    @DisplayName("결과 변환")
    class Mapping {

        @Test
        @DisplayName("도로명 결과의 모든 필드를 앱 모델에 맞춰 채운다")
        void mapsRoadAddressDocument() {
            given(kakaoLocalClient.searchAddress(any())).willReturn(addressResponse(roadDocument()));

            final PlaceView place = placeSearchFacade.search("테헤란로 123").getFirst();

            assertThat(place.roadAddress()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(place.jibunAddress()).isEqualTo("서울 강남구 역삼동 648-23");
            assertThat(place.buildingName()).isEqualTo("여삼빌딩");
            assertThat(place.dongmyun()).isEqualTo("역삼동");
            assertThat(place.roadName()).isEqualTo("테헤란로");
            assertThat(place.buildingNumber()).isEqualTo("123");
            assertThat(place.sido()).isEqualTo("서울");
            assertThat(place.sigungu()).isEqualTo("강남구");
            assertThat(place.x()).isEqualTo("127.031393491745");
            assertThat(place.y()).isEqualTo("37.4995539438207");
        }

        @Test
        @DisplayName("도로명이 없는 결과도 지번 쪽 값으로 시/도·시/군/구를 채운다")
        void fallsBackToJibunFields() {
            given(kakaoLocalClient.searchAddress(any())).willReturn(addressResponse(jibunOnlyDocument()));

            final PlaceView place = placeSearchFacade.search("역삼동").getFirst();

            assertThat(place.roadAddress()).isNull();
            assertThat(place.jibunAddress()).isEqualTo("서울 강남구 역삼동");
            assertThat(place.sido()).isEqualTo("서울");
            assertThat(place.sigungu()).isEqualTo("강남구");
            assertThat(place.dongmyun()).isEqualTo("역삼동");
            assertThat(place.roadName()).isNull();
            assertThat(place.buildingNumber()).isNull();
        }

        @Test
        @DisplayName("부번이 있으면 건물 번호를 123-4 로 잇는다")
        void joinsSubBuildingNumber() {
            given(kakaoLocalClient.searchAddress(any()))
                    .willReturn(addressResponse(new KakaoAddressSearchResponse.Document(
                            "서울 서초구 반포대로 222",
                            "127.0",
                            "37.5",
                            null,
                            new KakaoAddressSearchResponse.RoadAddress(
                                    "서울 서초구 반포대로 222", "서울", "서초구", "반포동", "반포대로", "222", "4", ""))));

            assertThat(placeSearchFacade.search("반포대로 222").getFirst().buildingNumber())
                    .isEqualTo("222-4");
        }

        @Test
        @DisplayName("카카오가 빈 문자열로 준 값은 null 로 바꾼다")
        void convertsEmptyStringToNull() {
            // 그대로 내보내면 앱의 null 검사에 걸리지 않아 건물명 자리에 빈칸 한 줄이 그려진다.
            given(kakaoLocalClient.searchAddress(any()))
                    .willReturn(addressResponse(new KakaoAddressSearchResponse.Document(
                            "서울 강남구 역삼동",
                            "127.0",
                            "37.5",
                            new KakaoAddressSearchResponse.Address("서울 강남구 역삼동", "서울", "강남구", ""),
                            new KakaoAddressSearchResponse.RoadAddress(
                                    "서울 강남구 테헤란로 1", "서울", "강남구", "", "테헤란로", "", "", ""))));

            final PlaceView place = placeSearchFacade.search("역삼동").getFirst();

            assertThat(place.buildingName()).isNull();
            assertThat(place.buildingNumber()).isNull();
            assertThat(place.dongmyun()).isNull();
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
                    .searchAddress(any());

            assertThatThrownBy(() -> placeSearchFacade.search("테헤란로 123"))
                    .isInstanceOf(PlaceSearchUnavailableException.class);
        }

        @Test
        @DisplayName("카카오가 준 상태·본문은 예외 메시지에 싣지 않는다")
        void doesNotLeakUpstreamDetail() {
            willThrow(new KakaoLocalApiException("kakao local api responded 401 UNAUTHORIZED"))
                    .given(kakaoLocalClient)
                    .searchAddress(any());

            assertThatThrownBy(() -> placeSearchFacade.search("테헤란로 123"))
                    .hasMessage("주소 검색에 실패했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }
}
