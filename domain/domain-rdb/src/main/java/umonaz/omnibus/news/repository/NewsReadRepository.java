package umonaz.omnibus.news.repository;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.news.rdb.entity.NewsRead;
import umonaz.omnibus.news.rdb.entity.NewsReadId;

public interface NewsReadRepository extends JpaRepository<NewsRead, NewsReadId> {

    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert ignore into omnibus.news_reads (news_id, user_id, read_at)
            select news.news_id, :userId, :now
            from omnibus.news news
            where news.published_at is not null
              and news.published_at <= :now
            """)
    int markAllRead(@Param("userId") UUID userId, @Param("now") LocalDateTime now);

    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert ignore into omnibus.news_reads (news_id, user_id, read_at)
            values (:newsId, :userId, :now)
            """)
    int markRead(@Param("newsId") UUID newsId, @Param("userId") UUID userId, @Param("now") LocalDateTime now);

    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert into omnibus.news_reads (news_id, user_id, read_at, dismissed_at)
            values (:newsId, :userId, :now, :now)
            on duplicate key update dismissed_at = :now
            """)
    int dismiss(@Param("newsId") UUID newsId, @Param("userId") UUID userId, @Param("now") LocalDateTime now);
}
