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

/**
 * 알림 페이지 「소식」 탭이 쓰는 조회·읽음.
 *
 * <p>소식을 만들거나 게시하는 조작은 여기 없다. 운영자용은 {@code NewsAdminFacade} 로 갈라 두어 사용자 경로에서
 * 부를 수 있는 메서드가 애초에 존재하지 않게 한다.
 *
 * <p>「게시되었는가」는 모든 메서드가 저장소 조건으로 확인한다. 읽고 나서 판정하는 경로를 만들지 않으면 초안이
 * 새어 나갈 자리도 없다.
 */
@Service
@RequiredArgsConstructor
public class NewsFacade {

    private final NewsRepository newsRepository;
    private final NewsReadRepository newsReadRepository;

    /** 게시된 소식 목록. 치운 소식은 빠지고, 읽음 여부가 함께 온다. */
    @Transactional(readOnly = true)
    public Page<NewsSummary> findPublished(final UUID userId, final Pageable pageable) {
        return newsRepository.findPublished(userId, now(), pageable);
    }

    /** MyDoor 뱃지에 뜨는 소식 미읽음 수. 목록과 같은 조건 위에서 센다. */
    @Transactional(readOnly = true)
    public long countUnread(final UUID userId) {
        return newsRepository.countUnread(userId, now());
    }

    /** 소식 상세. 아직 게시하지 않은 소식은 없는 것과 같은 답이 나간다. */
    @Transactional(readOnly = true)
    public NewsDetail findPublishedDetail(final UUID newsId) {
        return NewsDetail.of(newsRepository.findPublishedById(newsId, now()).orElseThrow(NewsNotFoundException::new));
    }

    /** 소식 탭에 들어올 때 부르는 일괄 읽음. 여러 번 불러도 결과가 같다. */
    @Transactional
    public int markAllRead(final UUID userId) {
        return newsReadRepository.markAllRead(userId, now());
    }

    /** 상세에 들어올 때 부르는 개별 읽음. 여러 번 불러도 처음 읽은 시각을 유지한다. */
    @Transactional
    public void markRead(final UUID userId, final UUID newsId) {
        final LocalDateTime now = now();
        requirePublished(newsId, now);
        newsReadRepository.markRead(newsId, userId, now);
    }

    /** 소식을 알림함에서 치운다. 소식 자체는 남고 이 사용자의 목록에서만 빠진다. */
    @Transactional
    public void dismiss(final UUID userId, final UUID newsId) {
        final LocalDateTime now = now();
        requirePublished(newsId, now);
        newsReadRepository.dismiss(newsId, userId, now);
    }

    /**
     * 손댈 수 있는 소식인지 먼저 본다.
     *
     * <p>외래 키가 「없는 소식」은 막아 주지만 「아직 게시하지 않은 소식」은 통과시킨다. 초안에 읽음 기록이 붙으면
     * 나중에 게시했을 때 그 사용자에게만 새 소식으로 뜨지 않는다.
     */
    private void requirePublished(final UUID newsId, final LocalDateTime now) {
        if (!newsRepository.existsByIdAndPublishedAtLessThanEqual(newsId, now)) {
            throw new NewsNotFoundException();
        }
    }

    /** 게시 판정과 읽음 기록의 시각 기준. 응답에 적히는 모든 시각과 같은 KST 벽시계다. */
    private LocalDateTime now() {
        return LocalDateTime.now(KstTime.ZONE);
    }
}
