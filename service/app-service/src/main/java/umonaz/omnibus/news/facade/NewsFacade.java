package umonaz.omnibus.news.facade;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.news.exception.NewsNotFoundException;
import umonaz.omnibus.news.projection.NewsDetail;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.repository.NewsReadRepository;
import umonaz.omnibus.news.repository.NewsRepository;
import umonaz.omnibus.utils.KstTime;

@Service
@RequiredArgsConstructor
public class NewsFacade {

    private final NewsRepository newsRepository;
    private final NewsReadRepository newsReadRepository;

    @Transactional(readOnly = true)
    public Page<NewsSummary> findPublished(final UUID userId, final Pageable pageable) {
        return newsRepository.findPublished(userId, now(), pageable);
    }

    @Transactional(readOnly = true)
    public long countUnread(final UUID userId) {
        return newsRepository.countUnread(userId, now());
    }

    @Transactional(readOnly = true)
    public NewsDetail findPublishedDetail(final UUID newsId) {
        return NewsDetail.of(newsRepository.findPublishedById(newsId, now()).orElseThrow(NewsNotFoundException::new));
    }

    @Transactional
    public int markAllRead(final UUID userId) {
        return newsReadRepository.markAllRead(userId, now());
    }

    @Transactional
    public void markRead(final UUID userId, final UUID newsId) {
        final LocalDateTime now = now();
        requirePublished(newsId, now);
        newsReadRepository.markRead(newsId, userId, now);
    }

    @Transactional
    public void dismiss(final UUID userId, final UUID newsId) {
        final LocalDateTime now = now();
        requirePublished(newsId, now);
        newsReadRepository.dismiss(newsId, userId, now);
    }

    private void requirePublished(final UUID newsId, final LocalDateTime now) {
        if (!newsRepository.existsByIdAndPublishedAtLessThanEqual(newsId, now)) {
            throw new NewsNotFoundException();
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(KstTime.ZONE);
    }
}
