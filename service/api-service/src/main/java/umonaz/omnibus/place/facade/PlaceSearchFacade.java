package umonaz.omnibus.place.facade;

import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import umonaz.omnibus.client.kakao.KakaoAddressSearchResponse;
import umonaz.omnibus.client.kakao.KakaoLocalApiException;
import umonaz.omnibus.client.kakao.KakaoLocalClient;
import umonaz.omnibus.place.exception.PlaceSearchUnavailableException;
import umonaz.omnibus.place.projection.PlaceView;

/**
 * 빈소 위치 검색.
 *
 * <p>부고 작성 3단계에서 빈소를 고를 때 부른다. 앱이 카카오를 직접 부르지 않고 이 서버를 거치게 하려고 만든 자리라, 하는 일은 「부르고, 앱이 쓰던
 * 모양으로 바꿔 준다」 둘뿐이다.
 *
 * <p>{@code @Transactional} 이 없다. DB 를 만지지 않기 때문이다. 습관대로 붙이면 카카오 호출이 열린 트랜잭션 안에서 일어나, 외부 API 가
 * 늦어지는 동안 커넥션을 하나 붙잡고 있게 된다.
 */
@Service
@RequiredArgsConstructor
public class PlaceSearchFacade {

    private final KakaoLocalClient kakaoLocalClient;

    /**
     * 검색어에 걸리는 빈소 후보를 찾는다.
     *
     * <p>공백만 있는 검색어는 카카오를 부르지 않고 빈 목록을 준다. 앱의 검색창은 타자 한 번마다 요청을 보내므로, 지우다가 비워진 순간에도 요청이
     * 나간다. 그때마다 카카오 할당량을 쓰는 것은 아깝고, 결과도 어차피 비어 있다.
     *
     * <p>400 으로 막지 않고 빈 목록을 주는 것은 검색창의 상태이지 잘못된 요청이 아니어서다. 400 을 받으면 앱은 오류 문구를 띄워야 한다.
     */
    public List<PlaceView> search(final String query) {
        final String normalized = Objects.isNull(query) ? "" : query.trim();

        if (normalized.isEmpty()) {
            return List.of();
        }

        return searchAddress(normalized);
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
