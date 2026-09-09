package umonaz.omnibus.news.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.rdb.entity.News;

public interface NewsRepository extends JpaRepository<News, UUID> {

    /**
     * 사용자가 보는 소식 목록. 게시된 것만, 최근 게시 순.
     *
     * <p>읽음 여부를 한 번의 조회로 함께 읽는다. 목록을 받은 뒤 읽음 기록을 따로 조회하면 소식 수만큼 질의가 더
     * 나가거나, 앱이 「읽은 id 목록」을 따로 들고 있어야 한다.
     *
     * <p>{@code newsRead} 는 연관이 아니라 조건을 직접 적는 조인이다. 소식과 읽음 기록은 사용자마다 달라
     * 엔티티 연관으로 묶으면 「누구의 기록인가」를 매핑이 알 수 없다.
     *
     * <p>치운 소식이 빠지는 조건이 {@code newsRead.dismissedAt is null} 하나인 것은 왼쪽 조인이기 때문이다.
     * 기록이 아예 없는 소식은 이 값이 비어 있어 같은 조건을 통과한다.
     *
     * <p>게시 시각을 {@code now} 와 견주는 것은 예약 게시 때문이다. 미래로 적어 둔 소식은 아직 뜨지 않는다.
     */
    @Query(
            value =
                    """
            select new umonaz.omnibus.news.projection.NewsSummary(
                news.id, news.title, news.contentType, news.publishedAt, newsRead.readAt)
            from News news
            left join NewsRead newsRead
                   on newsRead.id.newsId = news.id and newsRead.id.userId = :userId
            where news.publishedAt is not null
              and news.publishedAt <= :now
              and newsRead.dismissedAt is null
            order by news.publishedAt desc
            """,
            countQuery =
                    """
            select count(news)
            from News news
            left join NewsRead newsRead
                   on newsRead.id.newsId = news.id and newsRead.id.userId = :userId
            where news.publishedAt is not null
              and news.publishedAt <= :now
              and newsRead.dismissedAt is null
            """)
    Page<NewsSummary> findPublished(@Param("userId") UUID userId, @Param("now") LocalDateTime now, Pageable pageable);

    /**
     * MyDoor 뱃지에 뜨는 소식 미읽음 수.
     *
     * <p>목록과 같은 조건 위에서 센다. 뱃지에 1 이 떠 있는데 목록에는 아무것도 없으면 사용자가 뱃지를 지울 방법이
     * 없어진다.
     */
    @Query(
            value =
                    """
            select count(news)
            from News news
            left join NewsRead newsRead
                   on newsRead.id.newsId = news.id and newsRead.id.userId = :userId
            where news.publishedAt is not null
              and news.publishedAt <= :now
              and newsRead.readAt is null
              and newsRead.dismissedAt is null
            """)
    long countUnread(@Param("userId") UUID userId, @Param("now") LocalDateTime now);

    /**
     * 사용자가 열 수 있는 소식 한 건.
     *
     * <p>게시 조건을 조회에 붙여 둔다. 읽고 나서 판정하면 초안을 「있음」으로 답하는 경로가 하나 생기고, ID 를
     * 훑는 것만으로 게시 전 공지의 존재가 새어 나간다.
     */
    @Query(
            value =
                    """
            select news
            from News news
            where news.id = :newsId
              and news.publishedAt is not null
              and news.publishedAt <= :now
            """)
    Optional<News> findPublishedById(@Param("newsId") UUID newsId, @Param("now") LocalDateTime now);

    /**
     * 사용자가 손댈 수 있는 소식인지. 읽음·치움이 초안에 붙지 않게 막는다.
     *
     * <p>NULL 은 어떤 비교에도 참이 되지 않으므로 {@code <=} 하나가 「게시되었고 게시 시각이 지났다」를 함께
     * 뜻한다. 초안에 읽음 기록이 붙으면 나중에 게시했을 때 그 사용자에게만 새 소식으로 뜨지 않는다.
     *
     * <p>본문을 읽지 않는 것은 상세가 아니라 존재 확인이기 때문이다. body 는 longtext 라 확인 한 번에
     * 딸려 오면 그만큼이 그대로 낭비다.
     */
    boolean existsByIdAndPublishedAtLessThanEqual(UUID id, LocalDateTime now);

    /** 운영자 목록. 초안까지 최근 등록 순으로 본다 — 아직 게시하지 않은 소식이 목록에 없으면 손댈 수가 없다. */
    Page<News> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
