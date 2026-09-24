package umonaz.omnibus.door.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("DoorFacade — 문 생성 시 기본 꾸미기 저장")
class DoorFacadeCreateDoorTest {

    /** DoorFacade 가 카탈로그에서 기본 꾸미기를 찾을 때 쓰는 이름. 시드 카탈로그의 값과 같아야 한다. */
    private static final String DEFAULT_HANDLE_NAME = "클래식 손잡이";

    private static final String DEFAULT_PAINT_NAME = "퍼플 도어";

    private static final Position HANDLE_POSITION = new Position(0.1, 0.508);

    private static final Map<String, Double> HANDLE_SIZE = Map.of("width", 0.2187);

    @Mock
    private DoorDecorationService doorDecorationService;

    @Mock
    private DoorService doorService;

    @Mock
    private UserFacade userFacade;

    @Mock
    private RelationLoader relationLoader;

    @InjectMocks
    private DoorFacade doorFacade;

    private Users user;
    private Handle handle;
    private Paint paint;

    @BeforeEach
    void setUp() {
        user = Users.builder().id(UUID.randomUUID()).build();
        handle = Handle.builder()
                .id(UUID.randomUUID())
                .position(HANDLE_POSITION)
                .size(HANDLE_SIZE)
                .build();
        paint = Paint.builder()
                .id(UUID.randomUUID())
                .handleColorName("purple")
                .paintAspectRatio(0.5)
                .build();
    }

    private void 카탈로그에_기본_장식이_있다() {
        given(doorDecorationService.findDoorDecorationByName(DEFAULT_HANDLE_NAME, Handle.class))
                .willReturn(Optional.of(handle));
        given(doorDecorationService.findDoorDecorationByName(DEFAULT_PAINT_NAME, Paint.class))
                .willReturn(Optional.of(paint));
        given(doorDecorationService.findDoorDecoration(handle.getId().toString(), Handle.class))
                .willReturn(handle);
        given(doorDecorationService.findDoorDecoration(paint.getId().toString(), Paint.class))
                .willReturn(paint);
    }

    private CurrentDoorDecoration 문을_만든다() {
        given(userFacade.findUser(user.getId().toString())).willReturn(user);
        // 잠근 채 문이 없음을 확인하고 붙인 것처럼 흉내 낸다. 붙인 뒤 다시 읽으면 문이 붙은 이 사용자가 나온다.
        given(userFacade.attachDoorIfAbsent(eq(user.getId()), any(Door.class)))
                .willAnswer(invocation -> user.setRelationShip(invocation.<Door>getArgument(1)));

        Door door = doorFacade.findMyDoorOrDefault(user.getId().toString());

        return door.getCurrentDoorDecoration();
    }

    @Test
    @DisplayName("기본 손잡이·페인트를 문과 같은 저장에 실어 보낸다")
    void createDoor_기본_손잡이와_페인트를_저장한다() {
        카탈로그에_기본_장식이_있다();

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration.getHandle()).isEqualTo(handle);
        assertThat(decoration.getPaint()).isEqualTo(paint);
    }

    @Test
    @DisplayName("기본 꾸미기는 id 리터럴이 아니라 카탈로그 이름으로 찾는다")
    void createDoor_기본_꾸미기를_이름으로_찾는다() {
        // id 를 코드에 박아 두면 시드 key 가 바뀌거나 다른 경로로 채운 환경에서 그 행이 없어 문 생성이 통째로 실패한다.
        카탈로그에_기본_장식이_있다();

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration.getHandle().getId()).isEqualTo(handle.getId());
        assertThat(decoration.getPaint().getId()).isEqualTo(paint.getId());
    }

    @Test
    @DisplayName("카탈로그에 기본 꾸미기가 없으면 그 항목만 건너뛰고 문은 만든다")
    void createDoor_카탈로그가_비어도_문은_만든다() {
        // 기본값을 못 골랐다고 문을 못 만들게 두면 신규 사용자의 GET /api/mydoor 가 통째로 막힌다.
        given(doorDecorationService.findDoorDecorationByName(DEFAULT_HANDLE_NAME, Handle.class))
                .willReturn(Optional.empty());
        given(doorDecorationService.findDoorDecorationByName(DEFAULT_PAINT_NAME, Paint.class))
                .willReturn(Optional.empty());

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration).isNotNull();
        assertThat(decoration.getHandle()).isNull();
        assertThat(decoration.getPaint()).isNull();
    }

    @Test
    @DisplayName("손잡이 layout 은 카탈로그의 position/size 를 그대로 옮긴다")
    void createDoor_손잡이_layout_을_카탈로그에서_가져온다() {
        카탈로그에_기본_장식이_있다();

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration.getCurrentHandleSettings().getSettings())
                .containsEntry("position", HANDLE_POSITION)
                .containsEntry("size", HANDLE_SIZE);
    }

    @Test
    @DisplayName("페인트 설정에 손잡이 색과 비율을 담아 손잡이 variant 를 고를 수 있게 한다")
    void createDoor_페인트_설정을_담는다() {
        카탈로그에_기본_장식이_있다();

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration.getCurrentPaintSettings().getSettings())
                .containsEntry("handleColorName", "purple")
                .containsEntry("aspectRatio", 0.5);
    }

    @Test
    @DisplayName("꾸미기가 문 생성과 같은 저장에 담겨, 생성 뒤 다시 패치하지 않는다")
    void createDoor_생성_뒤_다시_저장하지_않는다() {
        카탈로그에_기본_장식이_있다();

        문을_만든다();

        // 저장이 갈리면 카탈로그 조회가 실패했을 때 꾸미기가 빈 문만 남아 이 버그가 그대로 재현된다.
        verifyNoInteractions(doorService);
    }

    @Test
    @DisplayName("겹친 요청이 먼저 문을 붙였으면 새로 만든 문이 아니라 그 문을 돌려준다 — 고아 문 방지")
    void createDoor_먼저_붙은_문을_돌려준다() {
        // 가입 직후 GET /api/mydoor 가 겹쳐 불린 상황. 이 요청이 읽을 땐 문이 없었지만, 잠금을 얻었을 땐 앞 요청의 문이 붙어 있다.
        카탈로그에_기본_장식이_있다();
        Door existing = Door.builder().id(UUID.randomUUID()).build();
        Users reloaded = Users.builder().id(user.getId()).build().setRelationShip(existing);
        given(userFacade.findUser(user.getId().toString())).willReturn(user, reloaded);
        given(userFacade.attachDoorIfAbsent(eq(user.getId()), any(Door.class))).willReturn(reloaded);

        Door door = doorFacade.findMyDoorOrDefault(user.getId().toString());

        assertThat(door).isSameAs(existing);
    }

    @Test
    @DisplayName("문이 이미 있으면 붙이러 가지 않고 그 문을 돌려준다")
    void 문이_있으면_만들지_않는다() {
        Door existing = Door.builder().id(UUID.randomUUID()).build();
        user.setRelationShip(existing);
        given(userFacade.findUser(user.getId().toString())).willReturn(user);

        assertThat(doorFacade.findMyDoorOrDefault(user.getId().toString())).isSameAs(existing);
        verifyNoInteractions(doorDecorationService);
    }

    @Test
    @DisplayName("문과 꾸미기의 양방향 관계를 이어 둔다")
    void createDoor_양방향_관계를_잇는다() {
        카탈로그에_기본_장식이_있다();

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration.getDoor()).isSameAs(user.getDoor());
        assertThat(user.getDoor().getUser()).isSameAs(user);
    }
}
