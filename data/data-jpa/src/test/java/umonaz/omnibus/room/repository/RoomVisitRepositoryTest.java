package umonaz.omnibus.room.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.Role;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 방 조회수의 중복 제거가 DB 에서 서는지 확인한다.
 *
 * <p>「같은 사람이 같은 날 몇 번 들어와도 한 번」이 이 기능의 규칙이다. 애플리케이션에서 조회한 뒤 저장하면 문을 연달아 두드릴 때 두 요청이 같은 답을 읽어
 * 두 행이 들어가므로, 유니크 키와 INSERT IGNORE 한 문장에 규칙을 맡겼다. 그 한 문장이 실제로 두 번째 저장을 버리는지 본다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("RoomVisitRepository — 방 조회수 집계")
class RoomVisitRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private RoomVisitRepository roomVisitRepository;

    @Autowired
    private TestEntityManager entityManager;

    private static final LocalDate TODAY = LocalDate.of(2026, 9, 1);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);

    private UUID owner;
    private UUID visitor;
    private UUID otherVisitor;

    @BeforeEach
    void setUp() {
        owner = persistUser("주인");
        visitor = persistUser("방문자");
        otherVisitor = persistUser("다른 방문자");
    }

    @Test
    @DisplayName("첫 방문은 한 행으로 남는다")
    void recordsFirstVisit() {
        assertThat(recordVisit(visitor, TODAY)).isEqualTo(1);

        assertThat(countVisits()).isEqualTo(new RoomVisitCount(1L, 1L));
    }

    @Test
    @DisplayName("같은 사람이 같은 날 다시 들어와도 한 번으로 센다")
    void ignoresSameVisitorSameDay() {
        recordVisit(visitor, TODAY);

        assertThat(recordVisit(visitor, TODAY)).isZero();

        assertThat(countVisits()).isEqualTo(new RoomVisitCount(1L, 1L));
    }

    @Test
    @DisplayName("같은 사람이라도 날짜가 다르면 따로 센다")
    void countsSameVisitorOnDifferentDays() {
        recordVisit(visitor, YESTERDAY);
        recordVisit(visitor, TODAY);

        assertThat(countVisits()).isEqualTo(new RoomVisitCount(1L, 2L));
    }

    @Test
    @DisplayName("오늘 방문이 없어도 누적은 남는다")
    void keepsTotalWithoutTodayVisit() {
        recordVisit(visitor, YESTERDAY);
        recordVisit(otherVisitor, YESTERDAY);

        assertThat(countVisits()).isEqualTo(new RoomVisitCount(0L, 2L));
    }

    @Test
    @DisplayName("방문이 없는 방은 0 으로 센다 — 응답에 null 이 나가지 않는다")
    void countsEmptyRoomAsZero() {
        assertThat(countVisits()).isEqualTo(new RoomVisitCount(0L, 0L));
    }

    @Test
    @DisplayName("남의 방 방문은 내 조회수에 섞이지 않는다")
    void ignoresOtherOwnersVisits() {
        UUID otherOwner = persistUser("다른 주인");
        roomVisitRepository.recordVisit(UUID.randomUUID(), TODAY.atStartOfDay(), otherOwner, visitor, TODAY);

        assertThat(countVisits()).isEqualTo(new RoomVisitCount(0L, 0L));
    }

    private int recordVisit(final UUID visitorUserId, final LocalDate visitedOn) {
        return roomVisitRepository.recordVisit(
                UUID.randomUUID(),
                LocalDateTime.of(visitedOn, LocalDateTime.MIN.toLocalTime()),
                owner,
                visitorUserId,
                visitedOn);
    }

    private RoomVisitCount countVisits() {
        return roomVisitRepository.countVisits(owner, TODAY);
    }

    private UUID persistUser(final String name) {
        return entityManager
                .persist(Users.builder()
                        .name(name)
                        .gender(Gender.MALE)
                        .role(Role.USER)
                        .verificationAgency(VerificationAgency.NICE)
                        .ciHash(UUID.randomUUID().toString())
                        .diHash(UUID.randomUUID().toString())
                        .build())
                .getId();
    }
}
