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

/**
 * 운영자가 소식을 올리고 내리는 조작.
 *
 * <p>사용자 경로({@code NewsFacade})와 갈라 둔다. 한 클래스에 두면 사용자 화면을 그리는 코드에서 게시·수정
 * 메서드가 그대로 보이고, 「부르지 않기로 한다」가 유일한 방어가 된다.
 *
 * <p>권한은 여기서 보지 않는다. {@code /api/admin/**} 경로 전체가 {@code SecurityConfig} 에서 ADMIN 권한을
 * 요구하도록 묶여 있다. 메서드마다 애노테이션을 다는 방식이면 새로 만든 엔드포인트에 하나 빠뜨렸을 때 조용히
 * 열린다.
 */
@Service
@RequiredArgsConstructor
public class NewsAdminFacade {

    private final NewsRepository newsRepository;
    private final EventPublisher eventPublisher;

    /** 운영자 목록. 초안까지 최근 등록 순으로 본다. */
    @Transactional(readOnly = true)
    public Page<NewsSummary> findAll(final Pageable pageable) {
        return newsRepository.findAllByOrderByCreatedAtDesc(pageable).map(NewsSummary::of);
    }

    /** 운영자 상세. 게시 여부와 무관하게 읽는다 — 초안을 고치려면 먼저 보여야 한다. */
    @Transactional(readOnly = true)
    public NewsDetail findAny(final UUID newsId) {
        return NewsDetail.of(newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new));
    }

    /** 초안으로 등록한다. 게시는 별도 조작이다 — 쓰다 만 소식이 저장하자마자 뜨면 되돌릴 방법이 없다. */
    @Transactional
    public NewsDetail create(
            final NewsContentType contentType, final String title, final String body, final String linkUrl) {
        return NewsDetail.of(newsRepository.save(News.draft(contentType, title, body, linkUrl)));
    }

    /** 내용을 통째로 바꾼다. 게시 시각은 건드리지 않는다. */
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

    /**
     * 게시한다. 이미 게시된 소식에 다시 불러도 처음 게시 시각을 유지한다.
     *
     * <p>초안이 처음 게시될 때만 소식 게시 이벤트를 낸다. 이벤트 알림을 켠 사용자 전원에게 푸시가 나가는 조작이라, 게시 버튼을
     * 두 번 눌렀다고 같은 푸시가 두 번 가면 안 된다. 푸시는 커밋 뒤에 나가므로 게시가 롤백되면 푸시도 없다.
     *
     * <p>내렸다가 다시 올린 소식은 새 게시로 보고 한 번 더 보낸다. 게시 시각이 새로 찍혀 목록 맨 위로 올라오는 것과 같은 판단이다.
     */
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

    /** 게시를 내린다. 읽음 기록은 지우지 않는다 — 다시 올렸을 때 이미 본 사람에게 새 소식이 되면 안 된다. */
    @Transactional
    public NewsDetail unpublish(final UUID newsId) {
        final News news = newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new);
        news.unpublish();
        return NewsDetail.of(news);
    }
}
