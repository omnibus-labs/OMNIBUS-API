package umonaz.omnibus.news.projection;

import java.time.LocalDateTime;
import java.util.UUID;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;

public record NewsDetail(
        UUID newsId,
        String title,
        NewsContentType contentType,
        String body,
        String linkUrl,
        LocalDateTime publishedAt) {

    public static NewsDetail of(final News news) {
        return new NewsDetail(
                news.getId(),
                news.getTitle(),
                news.getContentType(),
                news.getBody(),
                news.getLinkUrl(),
                news.getPublishedAt());
    }
}
