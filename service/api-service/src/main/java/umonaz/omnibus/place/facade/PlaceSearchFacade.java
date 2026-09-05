package umonaz.omnibus.place.facade;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import umonaz.omnibus.client.kakao.KakaoAddressSearchResponse;
import umonaz.omnibus.client.kakao.KakaoKeywordSearchResponse;
import umonaz.omnibus.client.kakao.KakaoLocalApiException;
import umonaz.omnibus.client.kakao.KakaoLocalClient;
import umonaz.omnibus.place.exception.PlaceSearchRateLimitExceededException;
import umonaz.omnibus.place.exception.PlaceSearchUnavailableException;
import umonaz.omnibus.place.port.out.PlaceSearchRateLimiter;
import umonaz.omnibus.place.projection.PlaceView;

/**
 * 빈소 위치 검색.
 *
 * <p>부고 작성 3단계에서 빈소를 고를 때 부른다. 앱이 카카오를 직접 부르지 않고 이 서버를 거치게 하려고 만든 자리다.
 *
 * <p>주소 검색으로 먼저 찾고, 걸리는 곳이 없을 때만 장소 이름으로 다시 찾는다. 빈소를 입력하는 사람이 실제로 치는 말은 「서울성모병원 장례식장」이지
 * 「반포대로 222」가 아닌데, 카카오 주소 검색은 그 질의에 <b>빈 배열</b>을 돌려준다. 장소 이름은 주소가 아니기 때문이다. 주소 검색만 두면 이 화면의
 * 가장 흔한 입력이 아무것도 찾지 못한다.
 *
 * <p>{@code @Transactional} 이 없다. DB 를 만지지 않기 때문이다. 습관대로 붙이면 카카오 호출이 열린 트랜잭션 안에서 일어나, 외부 API 가
 * 늦어지는 동안 커넥션을 하나 붙잡고 있게 된다.
 */
@Service
@RequiredArgsConstructor
public class PlaceSearchFacade {

    private final KakaoLocalClient kakaoLocalClient;
    private final PlaceSearchRateLimiter placeSearchRateLimiter;

    /**
     * 검색어에 걸리는 빈소 후보를 찾는다.
     *
     * <p>공백만 있는 검색어는 카카오를 부르지 않고 빈 목록을 준다. 앱의 검색창은 타자 한 번마다 요청을 보내므로, 지우다가 비워진 순간에도 요청이
     * 나간다. 그때마다 카카오 할당량을 쓰는 것은 아깝고, 결과도 어차피 비어 있다.
     *
     * <p>400 으로 막지 않고 빈 목록을 주는 것은 검색창의 상태이지 잘못된 요청이 아니어서다. 400 을 받으면 앱은 오류 문구를 띄워야 한다.
     *
     * <p>호출량 차감은 검색어가 비지 않은 요청만 한다. 카카오를 부르지 않는 요청이 사람의 남은 검색 횟수를 깎으면, 검색어를 지웠다 다시 치는 것만으로
     * 한도가 줄어든다.
     */
    public List<PlaceView> search(final UUID loginUserId, final String query) {
        final String normalized = Objects.isNull(query) ? "" : query.trim();

        if (normalized.isEmpty()) {
            return List.of();
        }

        if (!placeSearchRateLimiter.tryConsume(loginUserId)) {
            throw new PlaceSearchRateLimitExceededException();
        }

        final List<PlaceView> addressMatches = searchAddress(normalized);

        // 주소로 걸린 것이 있으면 거기서 멈춘다. 주소 검색 결과라야 시/도·도로명 같은 필드가 쪼개져 오고,
        // 두 번째 호출은 결과가 없을 때만 나가므로 카카오 할당량이 검색 한 번에 두 배로 늘지 않는다.
        return addressMatches.isEmpty() ? searchKeyword(normalized) : addressMatches;
    }

    private List<PlaceView> searchAddress(final String query) {
        try {
            return kakaoLocalClient.searchAddress(query).documents().stream()
                    .map(PlaceSearchFacade::toPlaceView)
                    .toList();
        } catch (final KakaoLocalApiException e) {
            // 밖의 사정을 이 서비스의 오류 코드로 바꿔 단다. 카카오가 준 상태·본문은 여기서 끊고 앱에는 PLACE-001 만 나간다.
            throw new PlaceSearchUnavailableException();
        }
    }

    private List<PlaceView> searchKeyword(final String query) {
        try {
            return kakaoLocalClient.searchKeyword(query).documents().stream()
                    .map(PlaceSearchFacade::toPlaceView)
                    .toList();
        } catch (final KakaoLocalApiException e) {
            throw new PlaceSearchUnavailableException();
        }
    }

    /**
     * 주소 검색 결과 하나를 앱의 {@code Place} 모양으로 바꾼다.
     *
     * <p>도로명이 없으면 지번 쪽 값으로 되짚는다. 「역삼동」처럼 지번 단위로만 있는 곳은 {@code road_address} 가 통째로
     * {@code null} 이라, 도로명만 보고 채우면 시/도·시/군/구까지 함께 빈칸이 된다.
     */
    private static PlaceView toPlaceView(final KakaoAddressSearchResponse.Document document) {
        final KakaoAddressSearchResponse.RoadAddress roadAddress = document.roadAddress();
        final KakaoAddressSearchResponse.Address address = document.address();

        return new PlaceView(
                Objects.isNull(roadAddress) ? null : emptyToNull(roadAddress.addressName()),
                Objects.isNull(address) ? emptyToNull(document.addressName()) : emptyToNull(address.addressName()),
                Objects.isNull(roadAddress) ? null : emptyToNull(roadAddress.buildingName()),
                firstNonBlank(
                        Objects.isNull(roadAddress) ? null : roadAddress.region3depthName(),
                        Objects.isNull(address) ? null : address.region3depthName()),
                Objects.isNull(roadAddress) ? null : emptyToNull(roadAddress.roadName()),
                Objects.isNull(roadAddress) ? null : toBuildingNumber(roadAddress),
                firstNonBlank(
                        Objects.isNull(roadAddress) ? null : roadAddress.region1depthName(),
                        Objects.isNull(address) ? null : address.region1depthName()),
                firstNonBlank(
                        Objects.isNull(roadAddress) ? null : roadAddress.region2depthName(),
                        Objects.isNull(address) ? null : address.region2depthName()),
                document.x(),
                document.y());
    }

    /**
     * 장소 검색 결과 하나를 앱의 {@code Place} 모양으로 바꾼다.
     *
     * <p>행정구역·도로명·건물번호를 비운다. 키워드 검색은 주소를 완성된 문자열로만 주고 시/도, 도로명 같은 조각을 따로 주지 않는다. 「서울 서초구
     * 반포동 505」를 공백으로 잘라 채울 수도 있지만, 그것은 서버가 지어낸 값이라 실제와 어긋나도 아무도 모른다. 채우지 않으면 앱이 「없다」를 알고
     * 그리지 않는다.
     *
     * <p>장소 이름을 {@code buildingName} 에 담는다. 앱이 목록에서 굵게 그리는 자리가 그곳이고, 「서울성모장례식장」은 사용자가 고르는 이름
     * 그대로다.
     */
    private static PlaceView toPlaceView(final KakaoKeywordSearchResponse.Document document) {
        return new PlaceView(
                emptyToNull(document.roadAddressName()),
                emptyToNull(document.addressName()),
                emptyToNull(document.placeName()),
                null,
                null,
                null,
                null,
                null,
                document.x(),
                document.y());
    }

    /**
     * 건물 번호. 부번이 있으면 {@code 123-4} 로 붙인다.
     *
     * <p>카카오는 부번이 없을 때 {@code null} 이 아니라 빈 문자열을 준다. 그대로 이으면 뒤에 하이픈만 남은 {@code 123-} 이 된다.
     */
    private static String toBuildingNumber(final KakaoAddressSearchResponse.RoadAddress roadAddress) {
        final String mainNumber = emptyToNull(roadAddress.mainBuildingNo());

        if (Objects.isNull(mainNumber)) {
            return null;
        }

        final String subNumber = emptyToNull(roadAddress.subBuildingNo());
        return Objects.isNull(subNumber) ? mainNumber : mainNumber + "-" + subNumber;
    }

    /**
     * 빈 문자열을 {@code null} 로 바꾼다.
     *
     * <p>카카오는 「값 없음」을 빈 문자열로 준다. 그대로 내보내면 앱이 {@code null} 검사로는 걸러내지 못해, 건물명 자리에 빈칸 한 줄이 그려진다.
     */
    private static String emptyToNull(final String value) {
        return StringUtils.hasText(value) ? value : null;
    }

    private static String firstNonBlank(final String first, final String second) {
        return StringUtils.hasText(first) ? first : emptyToNull(second);
    }
}
