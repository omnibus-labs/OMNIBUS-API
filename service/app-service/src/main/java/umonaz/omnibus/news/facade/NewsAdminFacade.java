package umonaz.omnibus.news.facade;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.event.NewsPublishedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.news.exception.NewsNotFoundException;
import umonaz.omnibus.news.projection.NewsDetail;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;
import umonaz.omnibus.news.repository.NewsRepository;
import umonaz.omnibus.utils.KstTime;

@Service
@RequiredArgsConstructor
public class NewsAdminFacade {

    private final NewsRepository newsRepository;
    private final EventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public Page<NewsSummary> findAll(final Pageable pageable) {
        return newsRepository.findAllByOrderByCreatedAtDesc(pageable).map(NewsSummary::of);
    }

    @Transactional(readOnly = true)
    public NewsDetail findAny(final UUID newsId) {
        return NewsDetail.of(newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new));
    }

    @Transactional
    public NewsDetail create(
            final NewsContentType contentType, final String title, final String body, final String linkUrl) {
        return NewsDetail.of(newsRepository.save(News.draft(contentType, title, body, linkUrl)));
    }

    @Transactional
    public NewsDetail replaceContent(
            final UUID newsId,
            final NewsContentType contentType,
            final String title,
            final String body,
            final String linkUrl) {
        final News news = newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new);
        news.replaceContent(contentType, title, body, linkUrl);
        return NewsDetail.of(news);
    }

    @Transactional
    public NewsDetail publish(final UUID newsId) {
        final News news = newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new);
        final boolean firstPublish = Objects.isNull(news.getPublishedAt());
        news.publish(LocalDateTime.now(KstTime.ZONE));
        if (firstPublish) {
            eventPublisher.publish(new NewsPublishedEvent(news.getId(), news.getTitle(), news.getPublishedAt()));
        }
        return NewsDetail.of(news);
    }

    @Transactional
    public NewsDetail unpublish(final UUID newsId) {
        final News news = newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new);
        news.unpublish();
        return NewsDetail.of(news);
    }
}
