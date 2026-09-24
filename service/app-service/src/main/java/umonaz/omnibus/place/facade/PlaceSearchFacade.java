package umonaz.omnibus.place.facade;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import umonaz.omnibus.client.kakao.KakaoKeywordSearchResponse;
import umonaz.omnibus.client.kakao.KakaoLocalApiException;
import umonaz.omnibus.client.kakao.KakaoLocalClient;
import umonaz.omnibus.place.exception.PlaceSearchRateLimitExceededException;
import umonaz.omnibus.place.exception.PlaceSearchUnavailableException;
import umonaz.omnibus.place.port.out.PlaceSearchCache;
import umonaz.omnibus.place.port.out.PlaceSearchRateLimiter;
import umonaz.omnibus.place.projection.PlaceView;

/**
 * 빈소 위치 검색.
 *
 * <p>부고 작성 3단계에서 빈소를 고를 때 부른다. <b>장례식장만</b> 돌려준다. 빈소는 조문객이 찾아오는 자리라 장례식장이고, 카페나 회사가 목록에 섞이면
 * 부고에 그것이 빈소로 실릴 수 있다. 잘못 고른 것을 서버가 뒤늦게 알아볼 방법도 없다.
 *
 * <p>거르는 방법이 두 단계다.
 *
 * <ol>
 *   <li><b>검색어에 「장례식장」을 붙인다.</b> 사람은 「삼성서울병원」까지만 치는데, 그대로 물으면 카카오는 병원 832곳을 주고 장례식장은 한 곳도
 *       주지 않는다. 붙여서 물으면 「삼성서울병원 장례식장」이 첫 줄에 온다. 지역명도 같다 — 「부산」은 273,965곳이지만 「부산 장례식장」은
 *       83곳이다.
 *   <li><b>카카오 분류로 한 번 더 거른다.</b> 이름으로는 가릴 수 없다. 빈소인데 이름에 「장례식장」이 없는 곳이 10%고(「백합원」·「상례원」),
 *       이름에 「장례식장」이 있는데 빈소가 아닌 곳도 있다(「…장례식장 주차장」, ATM, 근조화환 꽃집).
 * </ol>
 *
 * <p>주소 검색({@code address.json})은 쓰지 않는다. 그쪽은 「서울 강남구 역삼동」 같은 <b>주소</b>를 돌려주는데, 그것은 고를 수 있는 빈소가
 * 아니다. 도로명·지번을 쳐도 이 검색은 그 근처 장례식장을 준다.
 *
 * <p>같은 검색어의 답은 한 시간 보관해 두고 다시 쓴다({@link PlaceSearchCache}). 이 화면에서 사람들이 치는 말은 크게 겹치고
 * — 대형 병원 이름과 시/도 이름이 대부분이다 — 장례식장 목록은 한 시간 안에 바뀌지 않는다.
 *
 * <p>{@code @Transactional} 이 없다. DB 를 만지지 않기 때문이다. 습관대로 붙이면 카카오 호출이 열린 트랜잭션 안에서 일어나, 외부 API 가
 * 늦어지는 동안 커넥션을 하나 붙잡고 있게 된다.
 */
@Service
@RequiredArgsConstructor
public class PlaceSearchFacade {

    /**
     * 남길 분류. 카카오 {@code category_name} 의 경로를 통째로 본다.
     *
     * <p>이름이 아니라 <b>분류</b>를 보는 것이 이 검색의 핵심이다. 빈소 449곳을 모아 보니 이름이 제각각이었다 — 「장례식장」이 90%,
     * 나머지는 「장례문화원」·「추모관」·「영안실」·「상례원」·「백합원」·「국화원」·「영락원」·「의례회관」·「연도실」이었다. 이름으로 거르면 이 10%가
     * 통째로 사라지는데, <b>카카오는 이들을 모두 같은 분류에 넣는다.</b> 그래서 분류 한 줄이 이름 패턴 목록을 대신한다.
     *
     * <p>반대로 이름에 「장례식장」이 들어가도 빈소가 아닌 것이 많다 — 「한중프라임장례식장 주차장」, 「하나은행365 서울성모병원장례식장」(ATM),
     * 「삼성서울병원 장례식장 근조화환」(꽃집). 이름으로 거르면 이것들이 빈소 목록에 올라온다.
     *
     * <p>같은 「장례」 아래의 <b>납골당·화장터·장의사는 뺀다.</b> 유골을 모시거나 태우는 자리이지 조문을 받는 자리가 아니다. 「반려동물장례」는
     * 아예 다른 가지({@code 가정,생활 > 반려동물 > 반려동물장례})라 함께 빠진다.
     *
     * <p>{@code startsWith} 인 것은 카카오가 나중에 단계를 더 쪼개도 따라가기 위해서다. 조사 시점(2026-09-05)에는 이 경로가 마지막
     * 단계였다.
     *
     * <p>{@code category_group_code} 로는 거를 수 없다. 카카오는 장례 쪽에 그룹 코드를 주지 않아 값이 늘 빈 문자열이다.
     */
    private static final String FUNERAL_HALL_CATEGORY = "가정,생활 > 장례 > 장례식장";

    /** 검색어에 이 말이 이미 있으면 덧붙이지 않는다. 「서울성모장례식장 장례식장」은 걸리는 곳이 오히려 줄었다. */
    private static final String FUNERAL_KEYWORD = "장례";

    /** 검색어에 붙일 말. */
    private static final String FUNERAL_HALL_SUFFIX = " 장례식장";

    /**
     * 카카오를 부르기 시작하는 검색어 길이.
     *
     * <p>한 글자로는 찾을 수 없다. 실측에서 한 글자 검색어 여덟 개 중 여섯 개가 0건이었고(「부」·「대」·「인」·「장」·「병」·「가」),
     * 결과가 나온 둘도 그 글자를 노린 곳이 아니라 어쩌다 이름에 든 곳이었다. 두 글자부터는 여덟 개 모두 쓸 만한 결과가 나왔다.
     *
     * <p>앱은 타자 한 번마다(500ms 디바운스) 요청을 보내므로 첫 글자에서도 한 번 나간다. 그 한 번은 결과가 없을 것이 거의 확실한데
     * 카카오 할당량은 그대로 쓴다. 「삼성서울병원」을 치는 동안 나가는 여섯 번 중 한 번이 여기서 줄어든다.
     */
    private static final int MINIMUM_QUERY_LENGTH = 2;

    private final KakaoLocalClient kakaoLocalClient;
    private final PlaceSearchRateLimiter placeSearchRateLimiter;
    private final PlaceSearchCache placeSearchCache;

    /**
     * 검색어에 걸리는 장례식장을 찾는다.
     *
     * <p>공백만 있는 검색어는 카카오를 부르지 않고 빈 목록을 준다. 앱의 검색창은 타자 한 번마다 요청을 보내므로, 지우다가 비워진 순간에도 요청이
     * 나간다. 그때마다 카카오 할당량을 쓰는 것은 아깝고, 결과도 어차피 비어 있다.
     *
     * <p>400 으로 막지 않고 빈 목록을 주는 것은 검색창의 상태이지 잘못된 요청이 아니어서다. 400 을 받으면 앱은 오류 문구를 띄워야 한다.
     *
     * <p>호출량 차감은 카카오를 실제로 부르는 요청만 한다. 부르지 않는 요청이 사람의 남은 검색 횟수를 깎으면, 검색어를 지웠다 다시 치는 것만으로
     * 한도가 줄어든다.
     */
    public List<PlaceView> search(final UUID loginUserId, final String query) {
        final String normalized = Objects.isNull(query) ? "" : query.trim();

        if (!isSearchable(normalized)) {
            return List.of();
        }

        if (!placeSearchRateLimiter.tryConsume(loginUserId)) {
            throw new PlaceSearchRateLimitExceededException();
        }

        // 호출량을 먼저 차감하고 보관분을 본다. 순서를 뒤집으면 같은 검색어를 반복하는 것만으로 한도를 무한히 피할 수 있다.
        // 제한은 사람이 서버를 얼마나 부를 수 있는지를 정하고, 보관은 서버가 카카오를 얼마나 부르는지를 줄인다.
        return placeSearchCache.find(normalized).orElseGet(() -> {
            final List<PlaceView> found = searchFuneralHalls(toFuneralHallQuery(normalized));
            placeSearchCache.put(normalized, found);
            return found;
        });
    }

    /**
     * 카카오에 물어볼 만한 검색어인가.
     *
     * <p>두 글자가 되기 전에는 묻지 않는다. 검색창을 치는 도중의 상태다.
     *
     * <p>글자나 숫자가 하나도 없어도 묻지 않는다. 검색어에 「장례식장」을 붙여 보내므로, {@code !@#$%} 나 이모지만 친 요청은
     * {@code !@#$% 장례식장} 이 되어 나가는데 <b>카카오가 앞의 부분을 무시하고 「장례식장」만 찾는다.</b> 그러면 아무 글자나 친 사람에게
     * 전국 장례식장 15곳이 떠오르고, 그중 하나가 부고의 빈소로 실릴 수 있다.
     *
     * <p>공백만 있는 검색어를 막는 것과 같은 이유이자 같은 결과다 — 400 이 아니라 빈 목록이다. 검색창을 치는 도중의 상태이지 잘못된 요청이
     * 아니다.
     *
     * <p>한글·영문·숫자를 가리지 않고 「글자냐」만 본다. 나라와 문자를 열거하면 빠뜨린 문자가 곧 검색이 되지 않는 사용자가 된다.
     */
    private static boolean isSearchable(final String query) {
        return query.codePointCount(0, query.length()) >= MINIMUM_QUERY_LENGTH
                && query.codePoints().anyMatch(Character::isLetterOrDigit);
    }

    /**
     * 장례식장을 찾는 검색어로 바꾼다.
     *
     * <p>사람이 치는 말은 「삼성서울병원」이지 「삼성서울병원 장례식장」이 아니다. 붙이지 않고 물으면 카카오는 병원을 주고, 분류로 거르고 나면 한 줄도
     * 남지 않는다. 지역명도 마찬가지다 — 「부산」은 273,965곳이지만 「부산 장례식장」은 83곳이다.
     */
    static String toFuneralHallQuery(final String query) {
        return query.contains(FUNERAL_KEYWORD) ? query : query + FUNERAL_HALL_SUFFIX;
    }

    private List<PlaceView> searchFuneralHalls(final String query) {
        try {
            return kakaoLocalClient.searchKeyword(query).documents().stream()
                    .filter(PlaceSearchFacade::isFuneralHall)
                    .map(PlaceSearchFacade::toPlaceView)
                    .toList();
        } catch (final KakaoLocalApiException e) {
            // 밖의 사정을 이 서비스의 오류 코드로 바꿔 단다. 카카오가 준 상태·본문은 여기서 끊고 앱에는 PLACE-001 만 나간다.
            throw new PlaceSearchUnavailableException();
        }
    }

    /**
     * 카카오 분류가 장례식장인가.
     *
     * <p>이름이 아니라 분류를 본다. 「하나은행365 서울성모병원장례식장」은 이름에 장례식장이 들어 있지만 분류는 ATM 이고, 그 자리에 빈소가 차려지지
     * 않는다.
     */
    private static boolean isFuneralHall(final KakaoKeywordSearchResponse.Document document) {
        return !Objects.isNull(document.categoryName())
                && document.categoryName().startsWith(FUNERAL_HALL_CATEGORY);
    }

    /**
     * 검색 결과 하나를 앱의 {@code Place} 모양으로 바꾼다.
     *
     * <p>행정구역·도로명·건물번호를 비운다. 카카오 장소 검색은 주소를 완성된 문자열로만 주고 시/도, 도로명 같은 조각을 따로 주지 않는다. 「서울
     * 서초구 반포동 505」를 공백으로 잘라 채울 수도 있지만, 「경기 성남시 분당구」처럼 시/군/구가 두 낱말인 주소에서 바로 어긋난다. 서버가 지어낸
     * 값은 틀려도 아무도 모르는 반면, 비워 두면 앱이 「없다」를 알고 그리지 않는다.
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
     * 빈 문자열을 {@code null} 로 바꾼다.
     *
     * <p>카카오는 「값 없음」을 빈 문자열로 준다. 그대로 내보내면 앱이 {@code null} 검사로는 걸러내지 못해, 도로명 자리에 빈칸 한 줄이 그려진다.
     */
    private static String emptyToNull(final String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
