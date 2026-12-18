package umonaz.omnibus.news.projection;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;

public record NewsSummary(
        UUID newsId, String title, NewsContentType contentType, LocalDateTime publishedAt, LocalDateTime readAt) {

    public boolean read() {
        return Objects.nonNull(readAt);
    }

    public static NewsSummary of(final News news) {
        return new NewsSummary(news.getId(), news.getTitle(), news.getContentType(), news.getPublishedAt(), null);
    }
}
