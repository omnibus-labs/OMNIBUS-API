package umonaz.omnibus.door.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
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
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.CurrentSign;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 문에서 뗀 표지판이 데이터베이스에서도 사라지는지 확인한다.
 *
 * <p>{@code DoorFacade.patchDoor} 가 하는 그대로를 흉내 낸다 — 트랜잭션이 끝나 분리된 문 그래프의 표지판 목록을 갈아 끼우고 {@code save} 로 병합한다.
 * 남길 표지판이 하나도 없는 경우가 사용자가 마지막 한 장을 떼고 「완료」를 누른 상황이며, 보고된 「지워지지 않는 표지판」이 바로 이 자리였다.
 *
 * <p>고아 제거({@code orphanRemoval})가 병합 경로에서도 도는지가 핵심이라 실제 스키마에 붙여 본다. 단위 테스트로는 컬렉션에서 빠졌다는 것까지만 알 수 있고,
 * 행이 지워졌는지는 알 수 없다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorRepository — 문에서 뗀 표지판 삭제(PATCH /api/mydoor)")
class DoorSignRemovalRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private DoorRepository doorRepository;

    @Autowired
    private TestEntityManager entityManager;

    private UUID doorId;

    @BeforeEach
    void setUp() {
        doorId = 표지판_두_장을_붙인_문을_만든다();
        entityManager.flush();
        entityManager.clear();
    }

    /**
     * 저장 요청 한 번을 흉내 낸다.
     *
     * <p>앞의 {@code clear} 로 문 그래프를 분리해 트랜잭션이 갈린 상태를 만들고, 뒤의 {@code clear} 로 저장이 커밋된 뒤 다시 읽는 상황을 만든다.
     */
    private List<String> 표지판을_남기고_저장한다(final int keepCount) {
        Door door = doorRepository.findWithDetailsById(doorId).orElseThrow();
        CurrentDoorDecoration decoration = door.getCurrentDoorDecoration();
        List<CurrentSign> keep = List.copyOf(decoration.getSigns().subList(0, keepCount));

        entityManager.clear();

        doorRepository.save(
                door.setRelationShip(decoration.toBuilder().signs(keep).build()));
        entityManager.flush();
        entityManager.clear();

        return doorRepository.findWithDetailsById(doorId).orElseThrow().getCurrentDoorDecoration().getSigns().stream()
                .map(currentSign -> currentSign.getSign().getName())
                .toList();
    }

    @Test
    @DisplayName("표지판을 전부 뗀 저장이 데이터베이스에서도 지운다")
    void 전부_뗀다() {
        assertThat(표지판을_남기고_저장한다(0)).isEmpty();
    }

    @Test
    @DisplayName("한 장만 남긴 저장이 나머지를 지운다")
    void 한_장만_남긴다() {
        assertThat(표지판을_남기고_저장한다(1)).hasSize(1);
    }

    @Test
    @DisplayName("전부 뗀 뒤 다시 읽어도 돌아오지 않는다 — 앱 재시작 뒤 GET /api/mydoor 와 같은 경로다")
    void 다시_읽어도_돌아오지_않는다() {
        표지판을_남기고_저장한다(0);
        entityManager.clear();

        assertThat(doorRepository
                        .findWithDetailsById(doorId)
                        .orElseThrow()
                        .getCurrentDoorDecoration()
                        .getSigns())
                .isEmpty();
    }

    private UUID 표지판_두_장을_붙인_문을_만든다() {
        Users user = entityManager.persist(Users.builder()
                .name("문주인")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("01000000001")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .image(persistAsset("https://cdn.example.com/profile.png"))
                .build()
                .setRelationShip(Door.builder().build()));

        CurrentDoorDecoration decoration = entityManager.persist(
                CurrentDoorDecoration.builder().door(user.getDoor()).build());

        entityManager.persist(CurrentSign.of(
                persistSign("표지판 A"), decoration, CurrentSignSetting.builder().build()));
        entityManager.persist(CurrentSign.of(
                persistSign("표지판 B"), decoration, CurrentSignSetting.builder().build()));

        return user.getDoor().getId();
    }

    private Sign persistSign(final String name) {
        return entityManager.persist(Sign.builder()
                .name(name)
                .image(persistAsset("https://cdn.example.com/" + name + ".png"))
                .width(0.3)
                .position(Position.builder().dx(0.2).dy(0.3).build())
                .aspectRatio(1.2)
                .build());
    }

    private Asset persistAsset(final String fullUri) {
        return entityManager.persist(Asset.builder()
                .fullURI(fullUri)
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .build());
    }
}
