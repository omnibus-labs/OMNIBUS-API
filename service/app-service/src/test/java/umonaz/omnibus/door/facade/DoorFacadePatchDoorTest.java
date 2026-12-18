package umonaz.omnibus.door.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.command.DoorCommand;
import umonaz.omnibus.door.domain.command.param.CurrentHandleParam;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("DoorFacade — 꾸미기 저장(PATCH /api/mydoor) 응답")
class DoorFacadePatchDoorTest {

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
    private Door door;
    private Handle handle;
    private Door 다시_읽은_문;

    @BeforeEach
    void setUp() {
        user = Users.builder().id(UUID.randomUUID()).build();
        door = Door.builder().id(UUID.randomUUID()).build();
        door.setRelationShip(CurrentDoorDecoration.builder().door(door).build());
        user.setRelationShip(door);

        handle = Handle.builder()
                .id(UUID.randomUUID())
                .position(new Position(0.1, 0.428))
                .size(Map.of("width", 0.2128))
                .build();

        다시_읽은_문 = Door.builder().id(door.getId()).build();
    }

    private Door 꾸미기를_저장한다() {
        given(userFacade.findUser(user.getId().toString())).willReturn(user);
        given(doorDecorationService.findDoorDecoration(handle.getId().toString(), Handle.class))
                .willReturn(handle);
        given(doorService.findDoor(door.getId().toString())).willReturn(다시_읽은_문);

        DoorCommand command = DoorCommand.builder()
                .currentHandleParam(CurrentHandleParam.builder()
                        .handleId(handle.getId().toString())
                        .build())
                .build();

        return doorFacade.patchMyDoor(command, user.getId().toString());
    }

    @Test
    @DisplayName("응답에 실리는 문은 저장이 끝난 뒤 다시 읽어 온 문이다")
    void patchMyDoor_저장_뒤_다시_읽은_문을_돌려준다() {
        assertThat(꾸미기를_저장한다()).isSameAs(다시_읽은_문);
    }

    @Test
    @DisplayName("재조회는 저장이 커밋된 뒤에 한다")
    void patchMyDoor_저장_뒤에_재조회한다() {
        꾸미기를_저장한다();

        InOrder inOrder = inOrder(doorService);
        inOrder.verify(doorService).updateDoor(any(Door.class));
        inOrder.verify(doorService).findDoor(door.getId().toString());
    }
}
