package umonaz.omnibus.users.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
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
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.room.rdb.core.vo.CurrentFloorSetting;
import umonaz.omnibus.room.rdb.core.vo.CurrentPropSetting;
import umonaz.omnibus.room.rdb.core.vo.CurrentWallSetting;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.current.CurrentInterior;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("UserRepository — 방 조회가 함께 읽는 범위")
class UserRoomFetchRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users owner;

    @BeforeEach
    void setUp() {
        owner = persistUserWithDecoratedRoom();
    }

    @Test
    @DisplayName("세션이 닫힌 뒤에도 벽·바닥·소품의 이미지를 읽을 수 있다")
    void findForRoomId_initializesInteriorImages() {
        Room room = detached(
                userRepository.findForRoomById(owner.getId()).orElseThrow().getRoom());

        CurrentInterior currentInterior = room.getCurrentInterior();
        assertThatCode(() -> {
                    assertThat(currentInterior.getWall().getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/wall.png");
                    assertThat(currentInterior.getFloor().getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/floor.png");
                    assertThat(currentInterior.getCurrentProps())
                            .singleElement()
                            .extracting(currentProp ->
                                    currentProp.getProp().getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/prop.png");
                })
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("세션이 닫힌 뒤에도 방 주인의 프로필 이미지를 읽을 수 있다")
    void findForRoomId_initializesOwnerProfileImage() {
        Room room = detached(
                userRepository.findForRoomById(owner.getId()).orElseThrow().getRoom());

        assertThatCode(() -> assertThat(room.getUser().getImage().getFullURI())
                        .isEqualTo("https://cdn.example.com/profile.png"))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("소품을 저장하고 커밋한 뒤 다시 읽어도 응답 연관이 모두 초기화된다")
    void findForRoomId_저장_뒤_재조회에서도_연관을_초기화한다() {
        Prop added = entityManager.persist(Prop.builder()
                .name("소품2")
                .image(persistAsset("https://cdn.example.com/prop2.png"))
                .build());
        CurrentInterior currentInterior =
                entityManager.find(Users.class, owner.getId()).getRoom().getCurrentInterior();
        currentInterior.setRelationShip(Stream.concat(
                        currentInterior.getCurrentProps().stream(),
                        Stream.of(CurrentProp.of(
                                added,
                                currentInterior,
                                CurrentPropSetting.builder().build())))
                .toList());
        entityManager.flush();
        entityManager.clear();

        Room room = detached(
                userRepository.findForRoomById(owner.getId()).orElseThrow().getRoom());

        assertThatCode(() -> assertThat(room.getCurrentInterior().getCurrentProps())
                        .extracting(
                                currentProp -> currentProp.getProp().getImage().getFullURI())
                        .containsExactlyInAnyOrder(
                                "https://cdn.example.com/prop.png", "https://cdn.example.com/prop2.png"))
                .doesNotThrowAnyException();
        assertThatCode(() -> assertThat(room.getUser().getImage().getFullURI())
                        .isEqualTo("https://cdn.example.com/profile.png"))
                .doesNotThrowAnyException();
    }

    private Room detached(final Room room) {
        entityManager.clear();
        return room;
    }

    private Users persistUserWithDecoratedRoom() {
        Users user = entityManager.persist(Users.builder()
                .name("방주인")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("01000000001")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .image(persistAsset("https://cdn.example.com/profile.png"))
                .build()
                .setRelationShip(Room.empty()));

        Wall wall = entityManager.persist(Wall.builder()
                .name("벽")
                .image(persistAsset("https://cdn.example.com/wall.png"))
                .build());
        Floor floor = entityManager.persist(Floor.builder()
                .name("바닥")
                .image(persistAsset("https://cdn.example.com/floor.png"))
                .build());
        Prop prop = entityManager.persist(Prop.builder()
                .name("소품")
                .image(persistAsset("https://cdn.example.com/prop.png"))
                .build());

        CurrentInterior currentInterior = user.getRoom()
                .getCurrentInterior()
                .setRelationShip(wall, CurrentWallSetting.builder().build())
                .setRelationShip(floor, CurrentFloorSetting.builder().build());
        currentInterior.setRelationShip(List.of(CurrentProp.of(
                prop, currentInterior, CurrentPropSetting.builder().build())));

        entityManager.flush();
        entityManager.clear();
        return user;
    }

    private Asset persistAsset(final String fullUri) {
        return entityManager.persist(Asset.builder()
                .fullURI(fullUri)
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .build());
    }
}
