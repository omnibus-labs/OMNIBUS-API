package umonaz.omnibus.asset.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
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
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("자산 회수 — 참조 확인과 사용 용량 집계")
class AssetReclaimRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TimeLineRepository timeLineRepository;

    @Autowired
    private SecretsRepository secretsRepository;

    @Autowired
    private TestEntityManager entityManager;

    private int sequence = 0;

    private Users persistUser(final Asset image) {
        return entityManager.persist(Users.builder()
                .name("사용자")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("010%08d".formatted(sequence++))
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .image(image)
                .build());
    }

    private Asset persistAsset(final UUID uploaderId, final long fileSize) {
        return entityManager.persist(Asset.builder()
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .fileName(UUID.randomUUID() + ".png")
                .encryptFileName(UUID.randomUUID().toString())
                .fullURI("http://localhost/api/asset/" + UUID.randomUUID())
                .uploaderId(uploaderId)
                .fileSize(fileSize)
                .build());
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("참조 확인")
    class ReferenceCheck {

        @Test
        @DisplayName("프로필에 붙어 있으면 참조로 잡힌다")
        void profileImageIsReference() {
            Asset asset = persistAsset(UUID.randomUUID(), 1_024L);
            persistUser(asset);
            flushAndClear();

            assertThat(userRepository.existsByImage_Id(asset.getId())).isTrue();
        }

        @Test
        @DisplayName("프로필에서 떼면 참조가 사라진다")
        void detachedProfileImageIsNotReference() {
            Asset asset = persistAsset(UUID.randomUUID(), 1_024L);
            Users user = persistUser(asset);
            flushAndClear();

            userRepository.findById(user.getId()).orElseThrow().changeImage(null);
            flushAndClear();

            assertThat(userRepository.existsByImage_Id(asset.getId())).isFalse();
        }

        @Test
        @DisplayName("타임라인에 담겨 있으면 참조로 잡힌다")
        void timelineImageIsReference() {
            Users user = persistUser(null);
            Asset asset = persistAsset(user.getId(), 1_024L);
            entityManager.persist(TimeLine.builder()
                    .date("2026-08-31")
                    .content("여행")
                    .images(List.of(asset))
                    .user(user)
                    .build());
            flushAndClear();

            assertThat(timeLineRepository.existsByImages_Id(asset.getId())).isTrue();
        }

        @Test
        @DisplayName("비밀에 담겨 있으면 참조로 잡힌다")
        void secretImageIsReference() {
            Users user = persistUser(null);
            Asset asset = persistAsset(user.getId(), 1_024L);
            entityManager.persist(Secrets.builder()
                    .text("비밀")
                    .images(List.of(asset))
                    .user(user)
                    .build());
            flushAndClear();

            assertThat(secretsRepository.existsByImages_Id(asset.getId())).isTrue();
        }

        @Test
        @DisplayName("어디에도 붙어 있지 않으면 세 곳 모두 참조가 없다")
        void orphanAssetHasNoReference() {
            Asset asset = persistAsset(UUID.randomUUID(), 1_024L);
            flushAndClear();

            assertThat(userRepository.existsByImage_Id(asset.getId())).isFalse();
            assertThat(timeLineRepository.existsByImages_Id(asset.getId())).isFalse();
            assertThat(secretsRepository.existsByImages_Id(asset.getId())).isFalse();
        }
    }

    @Nested
    @DisplayName("회수 뒤 상태")
    class AfterReclaim {

        @Test
        @DisplayName("회수한 자산의 크기는 사용 용량 합계에서 빠진다")
        void deletedAssetIsExcludedFromUsedStorage() {
            UUID uploaderId = UUID.randomUUID();
            Asset kept = persistAsset(uploaderId, 1_024L);
            Asset released = persistAsset(uploaderId, 4_096L);
            flushAndClear();

            assertThat(assetRepository.sumFileSizeByUploaderId(uploaderId)).isEqualTo(5_120L);

            assetRepository.findById(released.getId()).orElseThrow().delete();
            flushAndClear();

            assertThat(assetRepository.sumFileSizeByUploaderId(uploaderId)).isEqualTo(1_024L);
            assertThat(assetRepository.findById(kept.getId())).isPresent();
        }

        @Test
        @DisplayName("회수한 자산은 조회에서 빠져 다시 연결하거나 내려받을 수 없다")
        void deletedAssetIsNotLoadable() {
            Asset asset = persistAsset(UUID.randomUUID(), 1_024L);
            String encryptFileName = asset.getEncryptFileName();
            flushAndClear();

            assetRepository.findById(asset.getId()).orElseThrow().delete();
            flushAndClear();

            assertThat(assetRepository.findByIdAndDeletedAtIsNull(asset.getId()))
                    .isEmpty();
            assertThat(assetRepository.findByEncryptFileNameAndDeletedAtIsNull(encryptFileName))
                    .isEmpty();
        }
    }

    @Nested
    @DisplayName("업로더별 목록")
    class ListByUploader {

        @Test
        @DisplayName("본인이 올린 자산 중 회수되지 않은 것만 담는다")
        void onlyOwnLiveAssets() {
            UUID uploaderId = UUID.randomUUID();
            Asset mine = persistAsset(uploaderId, 1_024L);
            persistAsset(uploaderId, 1_024L).delete();
            // 남이 올린 자산 — 비밀·타임라인 이미지일 수 있다
            persistAsset(UUID.randomUUID(), 1_024L);
            // 시드가 넣은 공용 자산 — 업로더가 없다
            persistAsset(null, 1_024L);
            flushAndClear();

            assertThat(assetRepository.findAllByUploaderIdAndDeletedAtIsNull(uploaderId))
                    .extracting(Asset::getId)
                    .containsExactly(mine.getId());
        }
    }
}
