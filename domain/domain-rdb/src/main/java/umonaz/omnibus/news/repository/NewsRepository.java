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

    boolean existsByIdAndPublishedAtLessThanEqual(UUID id, LocalDateTime now);

    Page<News> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
