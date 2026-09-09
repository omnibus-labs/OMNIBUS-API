package umonaz.omnibus.api.news.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.news.projection.NewsSummary;

/**
 * 소식 목록 응답.
 *
 * <p>문 활동 알림 목록과 같은 모양이다 — 목록 + {@code pagination}, 뱃지에 쓰는 {@code unreadCount} 는
 * {@code pagination} 안에 함께 싣는다. 알림 페이지의 두 탭이 서로 다른 봉투를 쓰면 클라이언트가 탭마다 다른
 * 파싱을 두게 된다.
 *
 * <p>운영자 목록은 미읽음 개념이 없어 {@code unreadCount} 없이 만든다. 값이 없으면 응답에서 빠진다.
 */
@Getter
@RequiredArgsConstructor
@Builder
public final class NewsListResponse {

    @JsonProperty("news")
    private final List<NewsSummaryResponse> news;

    private final Pagination pagination;

    public static NewsListResponse of(final Page<NewsSummary> news, final long unreadCount) {
        return build(news, Pagination.of(news, unreadCount));
    }

    public static NewsListResponse of(final Page<NewsSummary> news) {
        return build(news, Pagination.of(news));
    }

    private static NewsListResponse build(final Page<NewsSummary> news, final Pagination pagination) {
        return NewsListResponse.builder()
                .news(news.getContent().stream().map(NewsSummaryResponse::of).toList())
                .pagination(pagination)
                .build();
    }
}
