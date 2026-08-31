package umonaz.omnibus.door.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Map;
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
import umonaz.omnibus.door.domain.command.DoorCommand;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("DoorFacade — 문 생성 시 기본 꾸미기 저장")
class DoorFacadeCreateDoorTest {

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
        DoorCommand command = DoorCommand.toDefault();
        given(doorDecorationService.findDoorDecoration(
                        command.currentHandleParam().handleId(), Handle.class))
                .willReturn(handle);
        given(doorDecorationService.findDoorDecoration(
                        command.currentPaintParam().paintId(), Paint.class))
                .willReturn(paint);
    }

    private CurrentDoorDecoration 문을_만든다() {
        given(userFacade.updateUser(any(Users.class))).willAnswer(invocation -> invocation.getArgument(0));

        Door door = doorFacade.createDoor(DoorCommand.toDefault(), user);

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
    @DisplayName("문과 꾸미기의 양방향 관계를 이어 둔다")
    void createDoor_양방향_관계를_잇는다() {
        카탈로그에_기본_장식이_있다();

        CurrentDoorDecoration decoration = 문을_만든다();

        assertThat(decoration.getDoor()).isSameAs(user.getDoor());
        assertThat(user.getDoor().getUser()).isSameAs(user);
    }
}
