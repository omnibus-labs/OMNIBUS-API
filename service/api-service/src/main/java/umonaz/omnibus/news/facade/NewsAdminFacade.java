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

    /** 게시한다. 이미 게시된 소식에 다시 불러도 처음 게시 시각을 유지한다. */
    @Transactional
    public NewsDetail publish(final UUID newsId) {
        final News news = newsRepository.findById(newsId).orElseThrow(NewsNotFoundException::new);
        news.publish(LocalDateTime.now(KstTime.ZONE));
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
