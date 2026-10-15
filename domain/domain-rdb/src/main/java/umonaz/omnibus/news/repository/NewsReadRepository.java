package umonaz.omnibus.news.repository;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.news.rdb.entity.NewsRead;
import umonaz.omnibus.news.rdb.entity.NewsReadId;

/**
 * 소식 읽음 기록. 세 가지 쓰기가 모두 한 문장이다.
 *
 * <p>「읽었는지 보고, 없으면 넣고, 있으면 고친다」를 애플리케이션에서 하면 두 요청이 같은 답을 읽어 두 행을 넣고,
 * 그 규칙 위반이 유니크 키 예외로만 드러난다. 그 예외는 트랜잭션을 통째로 되돌린다. 탭을 두 번 두드리는 것은
 * 실제로 일어나는 조작이라 경합을 DB 에 맡긴다.
 *
 * <p>컬럼 이름을 소문자로 적는다. MySQL 은 컬럼 이름을 대소문자 없이 보지만 테스트가 쓰는 H2 는 구별한다.
 * ({@code RoomVisitRepository} 와 같은 이유다.)
 *
 * <p>{@link Modifying} 에 {@code clearAutomatically} 를 걸지 않는다. 이 호출들 뒤에 같은 트랜잭션에서
 * 다시 읽는 것이 없고, 비우면 앞서 읽어 둔 엔티티가 준영속이 되어 지연 로딩이 끊긴다.
 */
public interface NewsReadRepository extends JpaRepository<NewsRead, NewsReadId> {

    /**
     * 소식 탭에 들어올 때 부르는 일괄 읽음.
     *
     * <p>게시된 소식 중 기록이 없는 것만 채운다. {@code INSERT IGNORE} 가 이미 있는 행을 조용히 버리므로 이미
     * 읽은 소식의 읽은 시각은 그대로고, 치운 소식은 치운 채로 남는다. 여러 번 불러도 결과가 같다.
     *
     * <p>사용자 수만큼이 아니라 소식 수만큼도 아닌 한 문장이다. 행을 하나씩 넣으면 소식 수만큼 INSERT 가 나간다.
     */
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

    /**
     * 상세에 들어올 때 부르는 개별 읽음. 이미 읽은 소식에 다시 불러도 처음 읽은 시각을 유지한다.
     *
     * <p>치운 소식에 불러도 치움은 풀리지 않는다 — 기록이 이미 있어 이 문장이 아무것도 하지 않는다.
     */
    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert ignore into omnibus.news_reads (news_id, user_id, read_at)
            values (:newsId, :userId, :now)
            """)
    int markRead(@Param("newsId") UUID newsId, @Param("userId") UUID userId, @Param("now") LocalDateTime now);

    /**
     * 소식을 알림함에서 치운다. 소식 자체는 남고 이 사람의 목록에서만 빠진다.
     *
     * <p>읽지 않은 소식을 바로 치우는 경우가 있어 넣을 때 읽은 시각도 함께 채운다. 치운 소식이 미읽음으로 남으면
     * 목록에 없는 건수가 뱃지에 남아 지울 방법이 없어진다.
     */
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
