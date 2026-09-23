package umonaz.omnibus.relation.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.jpa.JPQLTemplates;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.CurrentSign;
import umonaz.omnibus.door.domain.model.CurrentSignId;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;
import umonaz.omnibus.door.domain.model.vo.CurrentPaintSetting;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.domain.projection.current.RelationCurrentSignResponse;
import umonaz.omnibus.relation.domain.projection.relation.RelationDetailReponse;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.relation.repository.RelationRepositoryTestConfig;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
// 부트 설정은 relation 테스트끼리 공유한다. 패키지가 달라 자동 탐색으로는 잡히지 않아 직접 지정한다.
@ContextConfiguration(classes = RelationRepositoryTestConfig.class)
@DisplayName("RelationJpaLoader — 인연 목록의 문 미리보기")
class RelationDoorPreviewLoaderTest {

    /** 카탈로그에 등록된 손잡이 기본 좌표. 문 주인이 손잡이를 옮기기 전의 값이다. */
    private static final Position CATALOG_POSITION =
            Position.builder().dx(0.1).dy(0.508).build();

    private static final Map<String, Double> CATALOG_SIZE = Map.of("width", 0.1);

    /** 문 주인이 저장한 손잡이 layout. My Door 와 피드가 그리는 값이다. */
    private static final Map<String, Object> SAVED_LAYOUT =
            Map.of("position", Map.of("dx", 0.78, "dy", 0.42), "size", Map.of("width", 0.12));

    /** 표찰 카탈로그 기본값. 문 주인이 표찰을 옮기기 전의 값이다. */
    private static final Double SIGN_CATALOG_DX = 0.2;

    private static final Double SIGN_CATALOG_DY = 0.3;

    private static final Double SIGN_CATALOG_WIDTH = 0.3;

    private static final Double SIGN_CATALOG_ASPECT_RATIO = 1.2;

    /** 문 주인이 MY DOOR 에서 표찰을 옮겨 저장한 값. */
    private static final Double SIGN_SAVED_DX = 0.55;

    private static final Double SIGN_SAVED_DY = 0.65;

    private static final Double SIGN_SAVED_WIDTH = 0.44;

    private static final Double SIGN_SAVED_ASPECT_RATIO = 2.0;

    private static final Map<String, Object> SIGN_SAVED_LAYOUT = Map.of(
            "position",
            Map.of("dx", SIGN_SAVED_DX, "dy", SIGN_SAVED_DY),
            "width",
            SIGN_SAVED_WIDTH,
            "aspectRatio",
            SIGN_SAVED_ASPECT_RATIO);

    @Autowired
    private RelationRepository relationRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EntityManager em;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private RelationJpaLoader relationJpaLoader;

    private Users viewer;

    private int sequence = 0;

    @BeforeEach
    void setUp() {
        relationJpaLoader = new RelationJpaLoader(
                relationRepository, new JPAQueryFactory(JPQLTemplates.DEFAULT, em), new RelationRequestPolicy(30, 3));

        viewer = persistUser("뷰어");
    }

    @Test
    @DisplayName("손잡이는 카탈로그 기본 좌표가 아니라 문 주인이 저장한 좌표를 내려준다")
    void 손잡이는_저장된_layout을_내려준다() {
        Users partner = persistPartnerWithDecoratedDoor();

        RelationDetailReponse detail = loadFriendships();

        assertThat(detail.getRelationUserReponse().getUserId())
                .isEqualTo(partner.getId().toString());
        assertThat(detail.getRelationDecorationResponse()
                        .getRelationCurrentHandleResponse()
                        .getSettings())
                .isEqualTo(SAVED_LAYOUT);
    }

    @Test
    @DisplayName("손잡이 이미지는 페인트 색에 맞는 variant 로 내려간다")
    void 손잡이_이미지는_페인트_색에_맞춘다() {
        persistPartnerWithDecoratedDoor();

        RelationDetailReponse detail = loadFriendships();

        assertThat(detail.getRelationDecorationResponse()
                        .getRelationCurrentHandleResponse()
                        .getImageUrl())
                .isEqualTo("https://cdn.example.com/handle_purple.png");
    }

    @Test
    @DisplayName("페인트와 표찰도 함께 실린다")
    void 페인트와_표찰도_함께_실린다() {
        persistPartnerWithDecoratedDoor();

        RelationDetailReponse detail = loadFriendships();

        assertThat(detail.getRelationDecorationResponse().getRelationCurrentPaintResponse())
                .isNotNull()
                .satisfies(paint -> {
                    assertThat(paint.getImageUrl()).isEqualTo("https://cdn.example.com/paint.png");
                    assertThat(paint.getHandleColorName()).isEqualTo("purple");
                });
        assertThat(detail.getRelationDecorationResponse().getRelationCurrentSignResponses())
                .hasSize(1);
    }

    @Test
    @DisplayName("문을 꾸미지 않은 인연은 손잡이 없이 돌아온다")
    void 장식이_없으면_손잡이는_null이다() {
        Users bare = persistUser("맨문");
        entityManager.persist(CurrentDoorDecoration.builder()
                .door(bare.getDoor())
                .currentHandleSettings(CurrentHandleSetting.builder().build())
                .build());
        persistAcceptedRelation(bare, viewer);
        flushAndClear();

        RelationDetailReponse detail = loadFriendships();

        assertThat(detail.getRelationDecorationResponse().getRelationCurrentHandleResponse())
                .isNull();
    }

    @Test
    @DisplayName("표찰도 카탈로그 기본 좌표가 아니라 문 주인이 저장한 좌표를 내려준다")
    void 표찰은_저장된_layout을_내려준다() {
        persistPartnerWithDecoratedDoor(
                CurrentSignSetting.builder().settings(SIGN_SAVED_LAYOUT).build());

        RelationCurrentSignResponse sign = loadOnlySign();

        assertThat(sign.getPosition().getDx()).isEqualTo(SIGN_SAVED_DX);
        assertThat(sign.getPosition().getDy()).isEqualTo(SIGN_SAVED_DY);
        assertThat(sign.getWidth()).isEqualTo(SIGN_SAVED_WIDTH);
        assertThat(sign.getAspectRatio()).isEqualTo(SIGN_SAVED_ASPECT_RATIO);
    }

    @Test
    @DisplayName("좌표만 옮기면 크기·비율은 카탈로그 값이 유지된다")
    void 표찰_좌표만_옮긴_경우() {
        persistPartnerWithDecoratedDoor(CurrentSignSetting.builder()
                .settings(Map.of("position", Map.of("dx", SIGN_SAVED_DX, "dy", SIGN_SAVED_DY)))
                .build());

        RelationCurrentSignResponse sign = loadOnlySign();

        assertThat(sign.getPosition().getDx()).isEqualTo(SIGN_SAVED_DX);
        assertThat(sign.getWidth()).isEqualTo(SIGN_CATALOG_WIDTH);
        assertThat(sign.getAspectRatio()).isEqualTo(SIGN_CATALOG_ASPECT_RATIO);
    }

    @Test
    @DisplayName("표찰을 옮기지 않았으면 카탈로그 기본값으로 내려간다")
    void 표찰을_옮기지_않은_경우() {
        persistPartnerWithDecoratedDoor();

        RelationCurrentSignResponse sign = loadOnlySign();

        assertThat(sign.getPosition().getDx()).isEqualTo(SIGN_CATALOG_DX);
        assertThat(sign.getPosition().getDy()).isEqualTo(SIGN_CATALOG_DY);
        assertThat(sign.getWidth()).isEqualTo(SIGN_CATALOG_WIDTH);
        assertThat(sign.getAspectRatio()).isEqualTo(SIGN_CATALOG_ASPECT_RATIO);
    }

    @Test
    @DisplayName("layout 이 통째로 비어 있어도 카탈로그 값으로 그린다")
    void 표찰_빈_layout은_카탈로그로_대체() {
        persistPartnerWithRawSignSettings(Map.of());

        RelationCurrentSignResponse sign = loadOnlySign();

        assertThat(sign.getPosition().getDx()).isEqualTo(SIGN_CATALOG_DX);
        assertThat(sign.getPosition().getDy()).isEqualTo(SIGN_CATALOG_DY);
        assertThat(sign.getWidth()).isEqualTo(SIGN_CATALOG_WIDTH);
    }

    @Test
    @DisplayName("한쪽 축만 담긴 좌표는 쓰지 않는다 — 반쪽 좌표가 카탈로그 자리보다 더 엉뚱하다")
    void 표찰_반쪽_좌표는_카탈로그로_대체() {
        persistPartnerWithRawSignSettings(Map.of("position", Map.of("dx", SIGN_SAVED_DX)));

        RelationCurrentSignResponse sign = loadOnlySign();

        assertThat(sign.getPosition().getDx()).isEqualTo(SIGN_CATALOG_DX);
        assertThat(sign.getPosition().getDy()).isEqualTo(SIGN_CATALOG_DY);
    }

    @Test
    @DisplayName("소수점 없이 저장된 값(JSON 이 Integer 로 돌려주는 값)도 읽는다")
    void 표찰_정수로_저장된_값() {
        persistPartnerWithRawSignSettings(Map.of("position", Map.of("dx", 0, "dy", 1), "width", 1));

        RelationCurrentSignResponse sign = loadOnlySign();

        assertThat(sign.getPosition().getDx()).isEqualTo(0.0);
        assertThat(sign.getPosition().getDy()).isEqualTo(1.0);
        assertThat(sign.getWidth()).isEqualTo(1.0);
    }

    @Test
    @DisplayName("표찰 좌표는 dx/dy 로 나간다 — 손잡이와 같은 이름이다")
    void 좌표_키는_dx_dy() {
        persistPartnerWithDecoratedDoor(
                CurrentSignSetting.builder().settings(SIGN_SAVED_LAYOUT).build());

        JsonNode preview = objectMapper.valueToTree(loadFriendships().getRelationDecorationResponse());
        JsonNode signPosition = preview.get("signs").get(0).get("position");
        JsonNode handlePosition = preview.get("currentHandle").get("position");

        assertThat(signPosition.get("dx").asDouble()).isEqualTo(SIGN_SAVED_DX);
        assertThat(signPosition.get("dy").asDouble()).isEqualTo(SIGN_SAVED_DY);
        assertThat(signPosition.has("x")).isFalse();
        assertThat(signPosition.has("y")).isFalse();
        assertThat(handlePosition.has("dx")).isTrue();
    }

    private RelationCurrentSignResponse loadOnlySign() {
        List<RelationCurrentSignResponse> signs =
                loadFriendships().getRelationDecorationResponse().getRelationCurrentSignResponses();

        assertThat(signs).hasSize(1);
        return signs.get(0);
    }

    /** {@link CurrentSign#of} 를 거치지 않고 저장한다 — 카탈로그 값을 깔지 않은 행을 만들기 위해서다. */
    private void persistPartnerWithRawSignSettings(final Map<String, Object> settings) {
        persistPartnerWithDecoratedDoor();

        CurrentSign stored = em.createQuery("select cs from CurrentSign cs", CurrentSign.class)
                .getSingleResult();
        em.remove(stored);
        em.flush();

        entityManager.persist(CurrentSign.builder()
                .currentSignId(CurrentSignId.builder()
                        .doorId(stored.getCurrentSignId().getDoorId())
                        .doorElementId(stored.getCurrentSignId().getDoorElementId())
                        .build())
                .sign(em.getReference(Sign.class, stored.getCurrentSignId().getDoorElementId()))
                .currentDoorDecoration(em.getReference(
                        CurrentDoorDecoration.class, stored.getCurrentSignId().getDoorId()))
                .currentSignSetting(
                        CurrentSignSetting.builder().settings(settings).build())
                .build());
        flushAndClear();
    }

    private RelationDetailReponse loadFriendships() {
        List<RelationDetailReponse> content = relationJpaLoader
                .loadByUserIdWithDetails(PageRequest.of(0, 10), viewer.getId())
                .getContent();

        assertThat(content).hasSize(1);
        return content.get(0);
    }

    private Users persistPartnerWithDecoratedDoor() {
        return persistPartnerWithDecoratedDoor(CurrentSignSetting.builder().build());
    }

    /**
     * @param signSetting 문 주인이 저장한 표찰 layout. 비어 있으면 {@link CurrentSign#of} 가 카탈로그 값을 깔아 준다.
     */
    private Users persistPartnerWithDecoratedDoor(final CurrentSignSetting signSetting) {
        Users partner = persistUser("인연");

        Handle handle = entityManager.persist(Handle.builder()
                .name("손잡이")
                .image(persistAsset("https://cdn.example.com/handle.png"))
                .position(CATALOG_POSITION)
                .size(CATALOG_SIZE)
                .build());
        persistVariant(handle, "purple", "https://cdn.example.com/handle_purple.png");
        persistVariant(handle, "green", "https://cdn.example.com/handle_green.png");
        Paint paint = entityManager.persist(Paint.builder()
                .name("페인트")
                .image(persistAsset("https://cdn.example.com/paint.png"))
                .handleColorName("purple")
                .paintAspectRatio(0.6)
                .build());
        Sign sign = entityManager.persist(Sign.builder()
                .name("표찰")
                .image(persistAsset("https://cdn.example.com/sign.png"))
                .width(SIGN_CATALOG_WIDTH)
                .position(Position.builder()
                        .dx(SIGN_CATALOG_DX)
                        .dy(SIGN_CATALOG_DY)
                        .build())
                .aspectRatio(SIGN_CATALOG_ASPECT_RATIO)
                .build());

        CurrentDoorDecoration decoration = entityManager.persist(CurrentDoorDecoration.builder()
                .door(partner.getDoor())
                .handle(handle)
                .paint(paint)
                .currentHandleSettings(
                        CurrentHandleSetting.builder().settings(SAVED_LAYOUT).build())
                .currentPaintSettings(CurrentPaintSetting.builder()
                        .settings(Map.of("handleColorName", "purple", "aspectRatio", 0.6))
                        .build())
                .build());
        entityManager.persist(CurrentSign.of(sign, decoration, signSetting));

        persistAcceptedRelation(partner, viewer);
        flushAndClear();
        return partner;
    }

    private void persistVariant(final Handle handle, final String slot, final String imageUrl) {
        entityManager.persist(HandleVariant.builder()
                .handle(handle)
                .image(persistAsset(imageUrl))
                .slot(slot)
                .build());
    }

    private void persistAcceptedRelation(final Users owner, final Users target) {
        entityManager.persist(Relation.builder()
                .user(owner)
                .relationUser(target)
                .status(Status.ACCEPTED)
                .build());
    }

    private Users persistUser(final String name) {
        Users user = entityManager.persist(Users.builder()
                .name(name)
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("010%08d".formatted(sequence++))
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .build()
                .setRelationShip(Door.builder().build()));
        entityManager.flush();
        return user;
    }

    private Asset persistAsset(final String fullUri) {
        return entityManager.persist(Asset.builder()
                .fullURI(fullUri)
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .build());
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
