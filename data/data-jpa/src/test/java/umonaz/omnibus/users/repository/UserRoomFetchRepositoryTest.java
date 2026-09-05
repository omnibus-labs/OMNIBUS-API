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

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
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

    /**
     * 꾸미기를 하나 더 저장하고 커밋된 뒤 다시 읽는다. {@code RoomFacade.patchRoom} 이 서는 자리다.
     *
     * <p>앞의 {@code clear} 가 저장 트랜잭션이 끝나 영속성 컨텍스트가 비워진 상태를, 뒤의 {@code clear} 가 컨트롤러에서
     * {@code RoomResponse} 를 조립하는 시점(세션이 닫힌 상태)을 만든다. 같은 트랜잭션 안에서 읽으면 저장이 올려 둔
     * 인스턴스가 그대로 나와, 그때 만들어진 지연 로딩 프록시가 fetch join 을 걸어도 초기화되지 않는다.
     */
    @Test
    @DisplayName("소품을 저장하고 커밋한 뒤 다시 읽어도 응답 연관이 모두 초기화된다")
    void findForRoomId_저장_뒤_재조회에서도_연관을_초기화한다() {
        Prop added = entityManager.persist(Prop.builder()
                .name("소품2")
                .image(persistAsset("https://cdn.example.com/prop2.png"))
                .build());
        CurrentInterior currentInterior =
                entityManager.find(Users.class, owner.getId()).getRoom().getCurrentInterior();
        // 저장 요청이 실어 보내는 것은 방에 놓일 소품의 「전부」다. 이미 놓인 소품을 함께 넘겨야 그대로 남는다.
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

    /** 조회 결과를 세션에서 떼어 낸다. 트랜잭션이 끝난 뒤 컨트롤러가 응답 DTO 를 만드는 시점과 같은 상태다. */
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
