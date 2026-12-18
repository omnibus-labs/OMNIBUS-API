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

@Service
@RequiredArgsConstructor
public class PlaceSearchFacade {

    private static final String FUNERAL_HALL_CATEGORY = "가정,생활 > 장례 > 장례식장";

    private static final String FUNERAL_KEYWORD = "장례";

    private static final String FUNERAL_HALL_SUFFIX = " 장례식장";

    private static final int MINIMUM_QUERY_LENGTH = 2;

    private final KakaoLocalClient kakaoLocalClient;
    private final PlaceSearchRateLimiter placeSearchRateLimiter;
    private final PlaceSearchCache placeSearchCache;

    public List<PlaceView> search(final UUID loginUserId, final String query) {
        final String normalized = Objects.isNull(query) ? "" : query.trim();

        if (!isSearchable(normalized)) {
            return List.of();
        }

        if (!placeSearchRateLimiter.tryConsume(loginUserId)) {
            throw new PlaceSearchRateLimitExceededException();
        }

        return placeSearchCache.find(normalized).orElseGet(() -> {
            final List<PlaceView> found = searchFuneralHalls(toFuneralHallQuery(normalized));
            placeSearchCache.put(normalized, found);
            return found;
        });
    }

    private static boolean isSearchable(final String query) {
        return query.codePointCount(0, query.length()) >= MINIMUM_QUERY_LENGTH
                && query.codePoints().anyMatch(Character::isLetterOrDigit);
    }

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
            throw new PlaceSearchUnavailableException();
        }
    }

    private static boolean isFuneralHall(final KakaoKeywordSearchResponse.Document document) {
        return !Objects.isNull(document.categoryName())
                && document.categoryName().startsWith(FUNERAL_HALL_CATEGORY);
    }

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

    private static String emptyToNull(final String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
