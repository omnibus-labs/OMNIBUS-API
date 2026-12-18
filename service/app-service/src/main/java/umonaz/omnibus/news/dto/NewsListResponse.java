package umonaz.omnibus.news.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import umonaz.omnibus.common.response.Pagination;
import umonaz.omnibus.news.projection.NewsSummary;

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
