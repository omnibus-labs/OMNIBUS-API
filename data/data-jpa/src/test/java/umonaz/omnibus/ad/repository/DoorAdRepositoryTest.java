package umonaz.omnibus.ad.repository;

import static org.assertj.core.api.Assertions.assertThat;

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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorAdRepository — 전단지 조회와 부착 대상 산출")
class DoorAdRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 8, 30, 12, 0);

    @Autowired
    private DoorAdRepository doorAdRepository;

    @Autowired
    private TestEntityManager entityManager;

    private AdImage adImage;
    private Door door;
    private Users doorOwner;

    @BeforeEach
    void setUp() {
        Asset asset = entityManager.persist(Asset.builder()
                .fileName("flyer_0.png")
                .encryptFileName("encrypted-flyer-0")
                .fullURI("http://localhost/api/asset/flyer-0")
                .assetType(AssetType.STATIC_FLYER)
                .build());

        adImage = entityManager.persist(
                AdImage.builder().image(asset).linkUrl(null).build());

        // Door.user 는 mappedBy(역방향)이라 FK 는 users.door_id 에 있다. 문 주인은 Users 쪽에 문을 달아 저장한다.
        door = entityManager.persist(Door.builder().build());
        doorOwner = entityManager.persist(user("문주인").toBuilder().door(door).build());
    }

    @Nested
    @DisplayName("findActiveByDoorId — 문에 붙어 있는 전단지")
    class FindActiveByDoorId {

        @Test
        @DisplayName("붙은 순서대로 내려주고 지워진 전단지는 뺀다")
        void 활성만_붙은순서() {
            persistDoorAd(NOW.minusHours(36), false);
            DoorAd deleted = persistDoorAd(NOW.minusHours(24), true);
            persistDoorAd(NOW.minusHours(12), false);
            flushAndClear();

            List<DoorAd> found = doorAdRepository.findActiveByDoorId(door.getId());

            assertThat(found).hasSize(2);
            assertThat(found).extracting(DoorAd::getId).doesNotContain(deleted.getId());
            assertThat(found).extracting(DoorAd::getAttachedAt).containsExactly(NOW.minusHours(36), NOW.minusHours(12));
        }

        @Test
        @DisplayName("이미지와 asset 을 함께 읽는다 — open-in-view 가 꺼져 있어 응답 시점에는 세션이 없다")
        void 이미지까지_함께읽는다() {
            persistDoorAd(NOW.minusHours(12), false);
            flushAndClear();

            DoorAd found = doorAdRepository.findActiveByDoorId(door.getId()).get(0);

            assertThat(found.getAdImage().imageUrl()).isEqualTo("http://localhost/api/asset/flyer-0");
        }
    }

    @Nested
    @DisplayName("findAttachTargets — 전단지를 붙여야 할 문")
    class FindAttachTargets {

        @Test
        @DisplayName("미접속 문 하나를 활성 수·마지막 부착 시각과 함께 준다")
        void 미접속문_집계까지() {
            setLastLoginAt(doorOwner, NOW.minusHours(36));
            persistDoorAd(NOW.minusHours(24), false);
            persistDoorAd(NOW.minusHours(20), true);
            flushAndClear();

            List<DoorAdAttachTarget> targets = findTargets(NOW.minusHours(12), 15);

            assertThat(targets).hasSize(1);
            assertThat(targets.get(0).doorId()).isEqualTo(door.getId());
            assertThat(targets.get(0).doorOwnerUserId()).isEqualTo(doorOwner.getId());
            assertThat(targets.get(0).lastLoginAt()).isEqualTo(NOW.minusHours(36));
            // 활성은 지워지지 않은 1장, 마지막 부착 시각은 지워진 전단지까지 포함해 센다.
            assertThat(targets.get(0).activeCount()).isEqualTo(1);
            assertThat(targets.get(0).lastAttachedAt()).isEqualTo(NOW.minusHours(20));
        }

        @Test
        @DisplayName("한 장도 붙은 적 없으면 마지막 부착 시각이 비어 있다")
        void 부착이력없음_null() {
            setLastLoginAt(doorOwner, NOW.minusHours(36));
            flushAndClear();

            List<DoorAdAttachTarget> targets = findTargets(NOW.minusHours(12), 15);

            assertThat(targets).hasSize(1);
            assertThat(targets.get(0).activeCount()).isZero();
            assertThat(targets.get(0).lastAttachedAt()).isNull();
        }

        @Test
        @DisplayName("최근 접속한 문은 대상이 아니다")
        void 최근접속_제외() {
            setLastLoginAt(doorOwner, NOW.minusHours(1));
            flushAndClear();

            assertThat(findTargets(NOW.minusHours(12), 15)).isEmpty();
        }

        @Test
        @DisplayName("마지막 접속 시각이 없는 사용자는 기준이 없어 대상에서 뺀다")
        void 접속기록없음_제외() {
            flushAndClear();

            assertThat(findTargets(NOW.minusHours(12), 15)).isEmpty();
        }

        @Test
        @DisplayName("상한에 도달한 문은 후보에서 빠진다 — 한 페이지가 상한 문으로 채워지지 않게")
        void 상한도달_제외() {
            setLastLoginAt(doorOwner, NOW.minusDays(7));
            persistDoorAd(NOW.minusHours(30), false);
            persistDoorAd(NOW.minusHours(20), false);
            flushAndClear();

            assertThat(findTargets(NOW.minusHours(12), 2)).isEmpty();
            assertThat(findTargets(NOW.minusHours(12), 3)).hasSize(1);
        }

        @Test
        @DisplayName("문이 없는 사용자는 대상이 아니다")
        void 문없음_제외() {
            setLastLoginAt(doorOwner, NOW.minusHours(1));
            Users doorless = entityManager.persist(user("문없는사람"));
            setLastLoginAt(doorless, NOW.minusDays(3));
            flushAndClear();

            assertThat(findTargets(NOW.minusHours(12), 15)).isEmpty();
        }

        @Test
        @DisplayName("오래 비운 문부터 준다 — 나눠 읽어도 밀린 문이 뒤로 새지 않는다")
        void 오래된순() {
            setLastLoginAt(doorOwner, NOW.minusHours(20));

            Door otherDoor = entityManager.persist(Door.builder().build());
            Users otherOwner = entityManager.persist(
                    user("다른문주인").toBuilder().door(otherDoor).build());
            setLastLoginAt(otherOwner, NOW.minusDays(5));
            flushAndClear();

            List<DoorAdAttachTarget> targets = findTargets(NOW.minusHours(12), 15);

            assertThat(targets).extracting(DoorAdAttachTarget::doorId).containsExactly(otherDoor.getId(), door.getId());
        }
    }

    @Test
    @DisplayName("findActivePositionsByDoorIds — 겹침 회피용으로 좌표만 읽는다")
    void findActivePositionsByDoorIds_활성좌표만() {
        persistDoorAd(NOW.minusHours(24), false);
        persistDoorAd(NOW.minusHours(12), true);
        flushAndClear();

        List<DoorPosition> positions = doorAdRepository.findActivePositionsByDoorIds(List.of(door.getId()));

        assertThat(positions).hasSize(1);
        assertThat(positions.get(0).doorId()).isEqualTo(door.getId());
        assertThat(positions.get(0).dx()).isEqualTo(0.3);
        assertThat(positions.get(0).dy()).isEqualTo(0.4);
    }

    @Test
    @DisplayName("findWithDetailsById — 삭제된 전단지도 읽는다. 「이미 지워짐」과 「없음」을 구분해야 한다")
    void findWithDetailsById_삭제된것도_읽는다() {
        DoorAd deleted = persistDoorAd(NOW.minusHours(12), true);
        flushAndClear();

        assertThat(doorAdRepository.findWithDetailsById(deleted.getId())).isPresent();
        assertThat(doorAdRepository.findWithDetailsById(UUID.randomUUID())).isEmpty();
    }

    private List<DoorAdAttachTarget> findTargets(final LocalDateTime idleThreshold, final int maxActivePerDoor) {
        return doorAdRepository.findAttachTargets(idleThreshold, maxActivePerDoor, PageRequest.of(0, 100));
    }

    private DoorAd persistDoorAd(final LocalDateTime attachedAt, final boolean deleted) {
        DoorAd doorAd = DoorAd.builder()
                .door(door)
                .doorOwner(doorOwner)
                .adImage(adImage)
                .position(AdPosition.of(0.3, 0.4))
                .attachedAt(attachedAt)
                .build();

        if (deleted) {
            doorAd.delete(doorOwner, DeleteSource.MY_DOOR, attachedAt.plusMinutes(5));
        }

        return entityManager.persist(doorAd);
    }

    /** lastLoginAt 은 인증 경로에서 갱신 쿼리로만 채워지므로 테스트에서도 같은 방식으로 넣는다. */
    private void setLastLoginAt(final Users user, final LocalDateTime lastLoginAt) {
        entityManager
                .getEntityManager()
                .createQuery("update Users u set u.lastLoginAt = :lastLoginAt where u.id = :id")
                .setParameter("lastLoginAt", lastLoginAt)
                .setParameter("id", user.getId())
                .executeUpdate();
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
