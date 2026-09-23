package umonaz.omnibus.notification.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorActivityNotificationRepository — 문 활동 알림함")
class DoorActivityNotificationRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 16, 12, 0);

    @Autowired
    private DoorActivityNotificationRepository doorActivityNotificationRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users doorOwner;
    private Users actor;
    private Users otherActor;

    @BeforeEach
    void setUp() {
        doorOwner = entityManager.persist(user("문주인"));
        actor = entityManager.persist(user("남긴사람"));
        otherActor = entityManager.persist(user("다른사람"));
    }

    @Nested
    @DisplayName("findReceived — 알림 목록")
    class FindReceived {

        @Test
        @DisplayName("최근 순으로 내려주고 활동한 사람을 함께 읽는다 — open-in-view 가 꺼져 있어 응답 시점에는 세션이 없다")
        void 최근순_사람까지() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(3));
            persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(1));
            flushAndClear();

            List<DoorActivityNotification> found = 목록().getContent();

            assertThat(found)
                    .extracting(notification -> notification.getActor().getName())
                    .containsExactly("다른사람", "남긴사람");
        }

        @Test
        @DisplayName("알림함에서 지운 알림은 빠진다 — 문에 붙은 포스트잇과는 수명이 다르다")
        void 지운것_제외() {
            DoorActivityNotification dismissed = persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(2));
            dismissed.dismiss(NOW);
            persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(1));
            flushAndClear();

            assertThat(목록().getContent()).hasSize(1);
        }

        @Test
        @DisplayName("차단한 상대의 알림은 조회 시점에 걸러낸다 — 알림을 받은 뒤에 차단하는 경우가 있다")
        void 차단_제외() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(2));
            persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(1));
            entityManager.persist(UserBlock.of(doorOwner, actor));
            flushAndClear();

            assertThat(목록().getContent())
                    .extracting(notification -> notification.getActor().getName())
                    .containsExactly("다른사람");
        }

        @Test
        @DisplayName("남의 알림함은 보이지 않는다")
        void 남의것_제외() {
            Users otherOwner = entityManager.persist(user("다른문주인"));
            entityManager.persist(
                    DoorActivityNotification.of(otherOwner, actor, DoorActivityType.NEW_POSTIT, UUID.randomUUID()));
            flushAndClear();

            assertThat(목록().getContent()).isEmpty();
        }

        @Test
        @DisplayName("fetch join 이 붙어도 전체 건수를 센다 — count 질의를 따로 적어 둔 자리다")
        void 페이지_건수() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(3));
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(2));
            persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(1));
            flushAndClear();

            Page<DoorActivityNotification> firstPage =
                    doorActivityNotificationRepository.findReceived(doorOwner.getId(), PageRequest.of(0, 2));

            assertThat(firstPage.getContent()).hasSize(2);
            assertThat(firstPage.getTotalElements()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("countUnread — MyDoor 뱃지")
    class CountUnread {

        @Test
        @DisplayName("읽지 않은 알림만 센다")
        void 미읽음만() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(2));
            persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(1));
            flushAndClear();

            assertThat(doorActivityNotificationRepository.countUnread(doorOwner.getId()))
                    .isEqualTo(2);

            doorActivityNotificationRepository.markAllRead(doorOwner.getId(), NOW);

            assertThat(doorActivityNotificationRepository.countUnread(doorOwner.getId()))
                    .isZero();
        }

        @Test
        @DisplayName("목록에서 빠지는 알림은 뱃지에서도 빠진다 — 지울 방법이 없는 뱃지를 남기지 않는다")
        void 목록과_같은_조건() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(3));
            DoorActivityNotification dismissed = persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(2));
            dismissed.dismiss(NOW);
            entityManager.persist(UserBlock.of(doorOwner, actor));
            flushAndClear();

            assertThat(doorActivityNotificationRepository.countUnread(doorOwner.getId()))
                    .isZero();
        }
    }

    @Nested
    @DisplayName("markAllRead — 일괄 읽음")
    class MarkAllRead {

        @Test
        @DisplayName("아직 읽지 않은 알림만 바꾼다 — 다시 불러도 결과가 같다")
        void 멱등() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(2));
            persist(otherActor, DoorActivityType.NEW_DOODLE, NOW.minusHours(1));
            flushAndClear();

            assertThat(doorActivityNotificationRepository.markAllRead(doorOwner.getId(), NOW))
                    .isEqualTo(2);
            assertThat(doorActivityNotificationRepository.markAllRead(doorOwner.getId(), NOW))
                    .isZero();
        }

        @Test
        @DisplayName("차단한 상대의 알림도 읽음으로 바꾼다 — 차단을 풀었을 때 오래된 뱃지가 되살아나지 않게")
        void 차단분도_함께() {
            persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(1));
            entityManager.persist(UserBlock.of(doorOwner, actor));
            flushAndClear();

            assertThat(doorActivityNotificationRepository.markAllRead(doorOwner.getId(), NOW))
                    .isEqualTo(1);
        }

        @Test
        @DisplayName("남의 알림함은 건드리지 않는다")
        void 남의것_제외() {
            Users otherOwner = entityManager.persist(user("다른문주인"));
            entityManager.persist(
                    DoorActivityNotification.of(otherOwner, actor, DoorActivityType.NEW_POSTIT, UUID.randomUUID()));
            flushAndClear();

            assertThat(doorActivityNotificationRepository.markAllRead(doorOwner.getId(), NOW))
                    .isZero();
        }
    }

    @Test
    @DisplayName("findByIdAndRecipientId — 남의 알림 ID 는 「없음」과 같은 답이 된다")
    void findByIdAndRecipientId_받는사람으로_좁힌다() {
        DoorActivityNotification mine = persist(actor, DoorActivityType.NEW_POSTIT, NOW.minusHours(1));
        Users otherOwner = entityManager.persist(user("다른문주인"));
        DoorActivityNotification theirs = entityManager.persist(
                DoorActivityNotification.of(otherOwner, actor, DoorActivityType.NEW_POSTIT, UUID.randomUUID()));
        flushAndClear();

        assertThat(doorActivityNotificationRepository.findByIdAndRecipientId(mine.getId(), doorOwner.getId()))
                .isPresent();
        assertThat(doorActivityNotificationRepository.findByIdAndRecipientId(theirs.getId(), doorOwner.getId()))
                .isEmpty();
    }

    private Page<DoorActivityNotification> 목록() {
        return doorActivityNotificationRepository.findReceived(doorOwner.getId(), PageRequest.of(0, 20));
    }

    /**
     * 알림 하나를 남긴다.
     *
     * <p>CREATED_AT 을 뒤에서 다시 적는 것은 목록 순서가 그 값에 달려 있기 때문이다. 감사 리스너가 넣는 값은 저장한
     * 순간의 시각이라, 연달아 저장하면 같은 마이크로초에 걸려 순서가 흔들린다.
     */
    private DoorActivityNotification persist(
            final Users actorUser, final DoorActivityType activityType, final LocalDateTime occurredAt) {
        DoorActivityNotification notification = entityManager.persist(
                DoorActivityNotification.of(doorOwner, actorUser, activityType, UUID.randomUUID()));
        entityManager.flush();
        entityManager
                .getEntityManager()
                .createQuery("update DoorActivityNotification n set n.createdAt = :createdAt where n.id = :id")
                .setParameter("createdAt", Timestamp.valueOf(occurredAt))
                .setParameter("id", notification.getId())
                .executeUpdate();
        return notification;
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
