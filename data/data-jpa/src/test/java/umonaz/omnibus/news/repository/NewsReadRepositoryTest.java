package umonaz.omnibus.news.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;
import umonaz.omnibus.news.rdb.entity.NewsRead;
import umonaz.omnibus.news.rdb.entity.NewsReadId;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 읽음 기록의 세 쓰기가 「여러 번 불러도 결과가 같다」를 지키는지 본다.
 *
 * <p>소식 탭 진입과 상세 진입은 연달아 두드릴 수 있는 화면이라, 같은 요청이 두 번 오는 것이 정상 흐름이다.
 * 조회하고 저장하는 방식이었다면 두 번째가 유니크 키 위반으로 트랜잭션을 통째로 되돌린다. 한 문장에 맡긴 판단이
 * 실제로 서는지가 여기서 드러난다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("NewsReadRepository — 읽음·치움 기록")
class NewsReadRepositoryTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 17, 12, 0);
    private static final LocalDateTime LATER = NOW.plusHours(1);

    @Autowired
    private NewsReadRepository newsReadRepository;

    @Autowired
    private TestEntityManager entityManager;

    private UUID userId;
    private UUID newsId;

    @BeforeEach
    void setUp() {
        userId = entityManager.persist(user("독자")).getId();
        newsId = persistNews(NOW.minusDays(1));
    }

    @Test
    @DisplayName("markAllRead — 게시된 소식만 채우고, 다시 불러도 아무것도 넣지 않는다")
    void markAllRead_멱등() {
        persistNews(null);
        persistNews(NOW.plusDays(1));
        flushAndClear();

        assertThat(newsReadRepository.markAllRead(userId, NOW)).isEqualTo(1);
        assertThat(newsReadRepository.markAllRead(userId, NOW)).isZero();
    }

    @Test
    @DisplayName("markAllRead — 이미 읽은 소식의 읽은 시각을 덮어쓰지 않는다")
    void markAllRead_읽은시각_유지() {
        newsReadRepository.markRead(newsId, userId, NOW);
        flushAndClear();

        newsReadRepository.markAllRead(userId, LATER);
        flushAndClear();

        assertThat(기록().getReadAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("markRead — 두 번 불러도 처음 읽은 시각을 유지한다")
    void markRead_멱등() {
        assertThat(newsReadRepository.markRead(newsId, userId, NOW)).isEqualTo(1);
        assertThat(newsReadRepository.markRead(newsId, userId, LATER)).isZero();
        flushAndClear();

        assertThat(기록().getReadAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("markRead — 이미 치운 소식에 불러도 치움이 풀리지 않는다")
    void markRead_치움을_풀지않는다() {
        newsReadRepository.dismiss(newsId, userId, NOW);
        flushAndClear();

        newsReadRepository.markRead(newsId, userId, LATER);
        flushAndClear();

        assertThat(기록().getDismissedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("dismiss — 읽지 않은 소식을 치우면 읽은 시각도 함께 채운다")
    void dismiss_읽음까지_채운다() {
        newsReadRepository.dismiss(newsId, userId, NOW);
        flushAndClear();

        assertThat(기록().getReadAt()).isEqualTo(NOW);
        assertThat(기록().getDismissedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("dismiss — 이미 읽은 소식을 치워도 읽은 시각은 그대로다")
    void dismiss_읽은시각_유지() {
        newsReadRepository.markRead(newsId, userId, NOW);
        flushAndClear();

        newsReadRepository.dismiss(newsId, userId, LATER);
        flushAndClear();

        assertThat(기록().getReadAt()).isEqualTo(NOW);
        assertThat(기록().getDismissedAt()).isEqualTo(LATER);
    }

    private NewsRead 기록() {
        return entityManager.find(NewsRead.class, new NewsReadId(newsId, userId));
    }

    private UUID persistNews(final LocalDateTime publishedAt) {
        News news = News.draft(NewsContentType.NATIVE, "소식", "본문", null);
        if (publishedAt != null) {
            news.publish(publishedAt);
        }
        return entityManager.persist(news).getId();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private static Users user(final String name) {
        return Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .build();
    }
}
