package umonaz.omnibus.device.repository;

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
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.device.rdb.constant.DevicePlatform;
import umonaz.omnibus.device.rdb.entity.DeviceToken;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.domain.model.vo.Setting;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DeviceTokenRepository — 기기 FCM 토큰")
class DeviceTokenRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 18, 12, 0);

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users owner;
    private Users other;

    @BeforeEach
    void setUp() {
        owner = entityManager.persist(user("주인", false));
        other = entityManager.persist(user("다른사람", false));
    }

    @Nested
    @DisplayName("register — 등록·갱신")
    class Register {

        @Test
        @DisplayName("처음 보는 토큰은 새 행으로 남는다")
        void 새토큰() {
            등록(owner, "token-a", NOW);

            DeviceToken saved = 하나뿐인_행();
            assertThat(saved.getUser().getId()).isEqualTo(owner.getId());
            assertThat(saved.getPlatform()).isEqualTo(DevicePlatform.ANDROID);
            assertThat(saved.getLastRegisteredAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("같은 사람이 같은 토큰을 다시 올리면 행을 늘리지 않고 시각만 갱신한다 — 앱이 켜질 때마다 부른다")
        void 같은토큰_시각갱신() {
            등록(owner, "token-a", NOW);
            등록(owner, "token-a", NOW.plusDays(3));

            assertThat(하나뿐인_행().getLastRegisteredAt()).isEqualTo(NOW.plusDays(3));
        }

        @Test
        @DisplayName("다른 계정에 묶여 있던 토큰은 지금 올린 사람에게 옮긴다 — 계정을 바꾼 기기로 이전 계정 알림이 가지 않게")
        void 계정전환_소유자이동() {
            등록(other, "token-a", NOW);
            등록(owner, "token-a", NOW.plusMinutes(1));

            assertThat(하나뿐인_행().getUser().getId()).isEqualTo(owner.getId());
            assertThat(deviceTokenRepository.findTokensByUserId(other.getId())).isEmpty();
        }

        @Test
        @DisplayName("토큰은 대소문자를 가린다 — FCM 토큰은 대소문자가 섞인 값이다")
        void 대소문자_구분() {
            등록(owner, "Token-A", NOW);
            등록(owner, "token-a", NOW);

            assertThat(deviceTokenRepository.findTokensByUserId(owner.getId()))
                    .containsExactlyInAnyOrder("Token-A", "token-a");
        }
    }

    @Nested
    @DisplayName("조회")
    class Find {

        @Test
        @DisplayName("사용자의 토큰은 최근 등록 순으로 읽는다 — 상한을 넘으면 뒤에서부터 지운다")
        void 최근등록순() {
            등록(owner, "old", NOW.minusDays(2));
            등록(owner, "new", NOW);
            등록(other, "others", NOW);
            flushAndClear();

            assertThat(deviceTokenRepository.findAllByUserIdOrderByLastRegisteredAtDesc(owner.getId()))
                    .extracting(DeviceToken::getToken)
                    .containsExactly("new", "old");
        }

        @Test
        @DisplayName("소식 푸시는 이벤트 알림을 켠 사람의 토큰만 읽는다")
        void 이벤트알림_수신자() {
            Users subscriber = entityManager.persist(user("구독자", true));
            등록(subscriber, "subscribed", NOW);
            등록(owner, "not-subscribed", NOW);

            assertThat(deviceTokenRepository.findTokensOfEventSubscribers()).containsExactly("subscribed");
        }

        @Test
        @DisplayName("설정이 통째로 비어 있는 예전 사용자는 소식 푸시 대상이 아니다 — 켠 적이 없다")
        void 설정없는_사용자_제외() {
            Users legacy = entityManager.persist(
                    user("예전사용자", false).toBuilder().setting(null).build());
            등록(legacy, "legacy", NOW);

            assertThat(deviceTokenRepository.findTokensOfEventSubscribers()).isEmpty();
        }
    }

    @Nested
    @DisplayName("삭제")
    class Delete {

        @Test
        @DisplayName("해제는 내 토큰만 지운다 — 남의 토큰을 넣어도 아무 일도 없다")
        void 내토큰만() {
            등록(other, "others", NOW);

            int deleted = deviceTokenRepository.deleteByUserIdAndToken(owner.getId(), "others");

            assertThat(deleted).isZero();
            assertThat(deviceTokenRepository.findTokensByUserId(other.getId())).containsExactly("others");
        }

        @Test
        @DisplayName("로그아웃·탈퇴는 그 사용자의 토큰을 전부 지운다")
        void 사용자토큰_전부() {
            등록(owner, "a", NOW);
            등록(owner, "b", NOW);
            등록(other, "c", NOW);

            deviceTokenRepository.deleteAllByUserId(owner.getId());

            assertThat(deviceTokenRepository.findTokensByUserId(owner.getId())).isEmpty();
            assertThat(deviceTokenRepository.findTokensByUserId(other.getId())).containsExactly("c");
        }

        @Test
        @DisplayName("FCM 이 무효라고 답한 토큰만 골라 지운다")
        void 무효토큰() {
            등록(owner, "dead", NOW);
            등록(owner, "alive", NOW);

            deviceTokenRepository.deleteAllByTokenIn(List.of("dead"));

            assertThat(deviceTokenRepository.findTokensByUserId(owner.getId())).containsExactly("alive");
        }
    }

    private void 등록(final Users user, final String token, final LocalDateTime now) {
        deviceTokenRepository.register(UUID.randomUUID(), user.getId(), token, DevicePlatform.ANDROID.name(), now);
    }

    private DeviceToken 하나뿐인_행() {
        flushAndClear();
        List<DeviceToken> all = deviceTokenRepository.findAll();
        assertThat(all).hasSize(1);
        return all.getFirst();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private static Users user(final String name, final boolean eventNoti) {
        Setting setting = Setting.createForEnrollment();
        setting.getNotificationSetting().setEventNoti(eventNoti);
        return Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .setting(setting)
                .build();
    }
}
