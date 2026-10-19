package umonaz.omnibus.users.repository;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.UUID;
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
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.notification.rdb.constant.DoorActivityType;
import umonaz.omnibus.notification.rdb.entity.DoorActivityNotification;
import umonaz.omnibus.obituary.rdb.entity.ObituaryContact;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.room.rdb.entity.RoomVisit;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 탈퇴(users 하드 삭제)가 users 를 가리키는 표를 FK 의 ON DELETE 로 정리하는지.
 *
 * <p>스키마는 엔티티 매핑에서 만들어지므로 이 테스트는 엔티티의 {@code @OnDelete} 를 확인한다. ddl-mode validate 는 ON DELETE 를
 * 검사하지 않아, V2026.10.03 마이그레이션과 {@code @OnDelete} 가 어긋나도 서버는 뜬다. 둘을 맞추는 자리가 이 테스트다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("users 삭제 — 참조 표 ON DELETE")
class UserDeleteCascadeTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    private static final ZonedDateTime NOW = ZonedDateTime.parse("2026-10-03T12:00:00+09:00[Asia/Seoul]");

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("탈퇴자가 어느 쪽이든 걸린 기록은 지워지고, 리워드 기록과 남의 문 전단지는 참조만 비워 남는다")
    void 탈퇴자_참조_정리() {
        Users withdrawn = persistUserWithDoor("탈퇴자");
        Users other = persistUserWithDoor("남은사람");
        AdImage adImage = persistAdImage();

        for (Users[] pair : new Users[][] {{withdrawn, other}, {other, withdrawn}}) {
            entityManager.persist(UserBlock.of(pair[0], pair[1]));
            entityManager.persist(Knock.free(pair[0], pair[1], NOW));
            entityManager.persist(RoomVisit.builder()
                    .owner(pair[0])
                    .visitor(pair[1])
                    .visitedOn(LocalDate.of(2026, 10, 3))
                    .build());
            entityManager.persist(
                    DoorActivityNotification.of(pair[0], pair[1], DoorActivityType.NEW_POSTIT, UUID.randomUUID()));
            entityManager.persist(PostItAttachCredit.freeUsed(pair[0], pair[1], NOW));
        }
        entityManager.persist(OwnerOnlyEntitlement.purchased(withdrawn, "pay-1"));
        entityManager.persist(UserLockPassword.register(withdrawn, "1234"));
        entityManager.persist(ObituaryContact.ofPhoneNumber(withdrawn, "가족", "01000000000"));
        entityManager.persist(ObituaryContact.ofMember(other, "친구", withdrawn));
        entityManager.persist(doorAd(withdrawn, adImage));
        DoorAd otherDoorAd = entityManager.persist(
                doorAd(other, adImage).delete(withdrawn, DeleteSource.MY_DOOR, NOW.toLocalDateTime()));
        RewardedAdVerification reward = entityManager.persist(RewardedAdVerification.builder()
                .transactionId("tx-1")
                .loginUser(withdrawn)
                .build());
        entityManager.flush();
        entityManager.clear();

        entityManager.remove(entityManager.find(Users.class, withdrawn.getId()));
        entityManager.flush();
        entityManager.clear();

        UUID id = withdrawn.getId();
        // 표마다 독립된 판정이라 하나가 실패해도 나머지 결과를 함께 본다.
        assertSoftly(softly -> {
            softly.assertThat(count(
                            "select count(b) from UserBlock b where b.blocker.id = :id or b.blocked.id = :id", id))
                    .isZero();
            softly.assertThat(
                            count("select count(k) from Knock k where k.knocker.id = :id or k.doorOwner.id = :id", id))
                    .isZero();
            softly.assertThat(
                            count("select count(v) from RoomVisit v where v.owner.id = :id or v.visitor.id = :id", id))
                    .isZero();
            softly.assertThat(count(
                            "select count(n) from DoorActivityNotification n where n.recipient.id = :id or n.actor.id = :id",
                            id))
                    .isZero();
            softly.assertThat(count(
                            "select count(c) from PostItAttachCredit c where c.author.id = :id or c.doorOwner.id = :id",
                            id))
                    .isZero();
            softly.assertThat(count("select count(e) from OwnerOnlyEntitlement e where e.user.id = :id", id))
                    .isZero();
            softly.assertThat(count("select count(l) from UserLockPassword l where l.user.id = :id", id))
                    .isZero();
            softly.assertThat(count(
                            "select count(o) from ObituaryContact o where o.ownerUser.id = :id or o.targetUser.id = :id",
                            id))
                    .isZero();
            softly.assertThat(count("select count(d) from DoorAd d where d.doorOwner.id = :id", id))
                    .isZero();

            softly.assertThat(entityManager
                            .find(DoorAd.class, otherDoorAd.getId())
                            .getDeletedBy())
                    .isNull();
            softly.assertThat(entityManager
                            .find(RewardedAdVerification.class, reward.getId())
                            .getLoginUser())
                    .isNull();
            softly.assertThat(entityManager.find(Users.class, other.getId())).isNotNull();
        });
    }

    private long count(final String jpql, final UUID userId) {
        return entityManager
                .getEntityManager()
                .createQuery(jpql, Long.class)
                .setParameter("id", userId)
                .getSingleResult();
    }

    private Users persistUserWithDoor(final String name) {
        Door door = entityManager.persist(Door.builder().build());
        return entityManager.persist(Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .door(door)
                .build());
    }

    private AdImage persistAdImage() {
        Asset asset = entityManager.persist(Asset.builder()
                .fileName("flyer.png")
                .encryptFileName("encrypted-flyer")
                .fullURI("http://localhost/api/asset/flyer")
                .assetType(AssetType.STATIC_FLYER)
                .build());
        return entityManager.persist(AdImage.builder().image(asset).build());
    }

    private static DoorAd doorAd(final Users doorOwner, final AdImage adImage) {
        return DoorAd.builder()
                .door(doorOwner.getDoor())
                .doorOwner(doorOwner)
                .adImage(adImage)
                .position(AdPosition.of(0.3, 0.4))
                .attachedAt(LocalDateTime.of(2026, 10, 3, 11, 0))
                .build();
    }
}
