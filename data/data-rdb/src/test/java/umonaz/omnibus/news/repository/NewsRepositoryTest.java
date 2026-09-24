package umonaz.omnibus.news.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.news.projection.NewsSummary;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 소식 목록·미읽음 수·상세가 「게시된 것만, 내 기록 기준으로」 나오는지 본다.
 *
 * <p>읽음 기록을 왼쪽 조인으로 붙이는 조회라, 기록이 <b>없는</b> 소식이 조건에서 빠지지 않는지가 이 조회의
 * 가장 쉬운 실수다. 아무도 읽지 않은 소식이 목록에서 통째로 사라지는 형태로 나타난다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("NewsRepository — 소식 목록·미읽음")
class NewsRepositoryTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 17, 12, 0);

    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private NewsReadRepository newsReadRepository;

    @Autowired
    private TestEntityManager entityManager;

    private UUID userId;
    private UUID otherUserId;

    @BeforeEach
    void setUp() {
        userId = entityManager.persist(user("독자")).getId();
        otherUserId = entityManager.persist(user("다른독자")).getId();
    }

    @Nested
    @DisplayName("findPublished — 사용자 목록")
    class FindPublished {

        @Test
        @DisplayName("게시된 소식만 최근 게시 순으로 준다. 초안과 예약 게시는 빠진다")
        void 게시된것만_최근순() {
            persist("먼저", NOW.minusDays(2));
            persist("나중", NOW.minusDays(1));
            persist("초안", null);
            persist("예약", NOW.plusDays(1));
            flushAndClear();

            assertThat(목록()).extracting(NewsSummary::title).containsExactly("나중", "먼저");
        }

        @Test
        @DisplayName("아무도 읽지 않은 소식도 목록에 뜬다 — 읽음 기록을 왼쪽 조인으로 붙인다")
        void 기록없어도_보인다() {
            persist("읽지 않은 소식", NOW.minusDays(1));
            flushAndClear();

            assertThat(목록()).singleElement().satisfies(news -> assertThat(news.read())
                    .isFalse());
        }

        @Test
        @DisplayName("읽은 소식은 목록에 남고 read 로만 갈린다")
        void 읽어도_남는다() {
            UUID newsId = persist("읽은 소식", NOW.minusDays(1));
            flushAndClear();

            newsReadRepository.markRead(newsId, userId, NOW);
            flushAndClear();

            assertThat(목록()).singleElement().satisfies(news -> assertThat(news.read())
                    .isTrue());
        }

        @Test
        @DisplayName("치운 소식은 치운 사람에게만 사라진다")
        void 치움은_사람마다() {
            UUID newsId = persist("치운 소식", NOW.minusDays(1));
            flushAndClear();

            newsReadRepository.dismiss(newsId, userId, NOW);
            flushAndClear();

            assertThat(목록()).isEmpty();
            assertThat(newsRepository
                            .findPublished(otherUserId, NOW, PageRequest.of(0, 20))
                            .getContent())
                    .hasSize(1);
        }

        @Test
        @DisplayName("남이 읽었다고 내 목록이 읽음이 되지 않는다")
        void 남의_읽음은_무관() {
            UUID newsId = persist("소식", NOW.minusDays(1));
            flushAndClear();

            newsReadRepository.markRead(newsId, otherUserId, NOW);
            flushAndClear();

            assertThat(목록()).singleElement().satisfies(news -> assertThat(news.read())
                    .isFalse());
        }

        @Test
        @DisplayName("페이지를 나눠도 전체 건수를 센다")
        void 페이지_건수() {
            persist("하나", NOW.minusDays(3));
            persist("둘", NOW.minusDays(2));
            persist("셋", NOW.minusDays(1));
            flushAndClear();

            assertThat(newsRepository
                            .findPublished(userId, NOW, PageRequest.of(0, 2))
                            .getTotalElements())
                    .isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("countUnread — MyDoor 뱃지")
    class CountUnread {

        @Test
        @DisplayName("목록에서 빠지는 소식은 뱃지에서도 빠진다")
        void 목록과_같은_조건() {
            UUID read = persist("읽은 것", NOW.minusDays(3));
            UUID dismissed = persist("치운 것", NOW.minusDays(2));
            persist("안 읽은 것", NOW.minusDays(1));
            persist("초안", null);
            flushAndClear();

            newsReadRepository.markRead(read, userId, NOW);
            newsReadRepository.dismiss(dismissed, userId, NOW);
            flushAndClear();

            assertThat(newsRepository.countUnread(userId, NOW)).isEqualTo(1);
        }

        @Test
        @DisplayName("읽지 않고 치운 소식도 뱃지에서 빠진다 — 목록에 없는 건수를 지울 방법이 없다")
        void 읽지않고_치운것도_빠진다() {
            UUID newsId = persist("바로 치운 것", NOW.minusDays(1));
            flushAndClear();

            newsReadRepository.dismiss(newsId, userId, NOW);
            flushAndClear();

            assertThat(newsRepository.countUnread(userId, NOW)).isZero();
        }
    }

    @Nested
    @DisplayName("게시 여부로 좁혀 읽기")
    class PublishedOnly {

        @Test
        @DisplayName("초안 ID 는 「없음」과 같은 답이 된다 — ID 를 훑어도 게시 전 공지가 새지 않는다")
        void 초안은_없음과_같다() {
            UUID draft = persist("초안", null);
            UUID published = persist("게시", NOW.minusDays(1));
            flushAndClear();

            assertThat(newsRepository.findPublishedById(draft, NOW)).isEmpty();
            assertThat(newsRepository.findPublishedById(published, NOW)).isPresent();
        }

        @Test
        @DisplayName("존재 확인도 같은 기준으로 본다 — 초안에 읽음 기록이 붙지 않게")
        void 존재확인도_같은기준() {
            UUID draft = persist("초안", null);
            UUID scheduled = persist("예약", NOW.plusDays(1));
            UUID published = persist("게시", NOW.minusDays(1));
            flushAndClear();

            assertThat(newsRepository.existsByIdAndPublishedAtLessThanEqual(draft, NOW))
                    .isFalse();
            assertThat(newsRepository.existsByIdAndPublishedAtLessThanEqual(scheduled, NOW))
                    .isFalse();
            assertThat(newsRepository.existsByIdAndPublishedAtLessThanEqual(published, NOW))
                    .isTrue();
        }
    }

    @Test
    @DisplayName("findAllByOrderByCreatedAtDesc — 운영자 목록은 초안까지 본다")
    void 운영자목록은_초안까지() {
        persist("게시", NOW.minusDays(1));
        persist("초안", null);
        flushAndClear();

        assertThat(newsRepository
                        .findAllByOrderByCreatedAtDesc(PageRequest.of(0, 20))
                        .getTotalElements())
                .isEqualTo(2);
    }

    private java.util.List<NewsSummary> 목록() {
        return newsRepository.findPublished(userId, NOW, PageRequest.of(0, 20)).getContent();
    }

    private UUID persist(final String title, final LocalDateTime publishedAt) {
        News news = News.draft(NewsContentType.NATIVE, title, "본문", null);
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
