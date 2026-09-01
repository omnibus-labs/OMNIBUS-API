package umonaz.omnibus.room.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.knock.facade.KnockFacade;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.room.RoomService;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.repository.RoomRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoomFacade — 꾸미기 저장(PATCH /api/myRoom) 응답")
class RoomFacadePatchRoomTest {

    @Mock
    private GetUserForRoomUseCase getUserUseCase;

    @Mock
    private RoomService roomService;

    @Mock
    private KnockFacade knockFacade;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomFacade roomFacade;

    private final UUID userId = UUID.randomUUID();

    /** 저장이 커밋된 뒤 조회(GET /api/myRoom)와 같은 loader 로 다시 읽어 온 방. */
    private Room 다시_읽은_방;

    @BeforeEach
    void setUp() {
        Room room = Room.empty();
        Users.builder().id(userId).build().setRelationShip(room);
        다시_읽은_방 = room;
    }

    private Room 꾸미기를_저장한다() {
        given(getUserUseCase.execute(userId)).willReturn(다시_읽은_방.getUser());

        return roomFacade.patchRoom(
                RoomCommand.builder()
                        .visitPermission(VisitPermission.PRIVATE_ONLY)
                        .build(),
                userId);
    }

    @Test
    @DisplayName("응답에 실리는 방은 저장이 끝난 뒤 다시 읽어 온 방이다")
    void patchRoom_저장_뒤_다시_읽은_방을_돌려준다() {
        // 저장 트랜잭션이 돌려준 방을 그대로 쓰면, 그 트랜잭션이 올려 둔 인스턴스라 지연 로딩 프록시가
        // 초기화되지 않은 채 컨트롤러까지 나가 500 이 난다. 재조회는 GET 과 같은 fetch join 그래프를 쓴다.
        assertThat(꾸미기를_저장한다()).isSameAs(다시_읽은_방);
    }

    @Test
    @DisplayName("재조회는 저장이 커밋된 뒤에 한다")
    void patchRoom_저장_뒤에_재조회한다() {
        // 순서가 뒤집히면 같은 트랜잭션 안에서 읽는 셈이라, 조회에 fetch join 을 걸어도 연관이 채워지지 않는다.
        꾸미기를_저장한다();

        InOrder inOrder = inOrder(roomService, getUserUseCase);
        inOrder.verify(roomService).patchRoom(any(RoomCommand.class), eq(userId));
        inOrder.verify(getUserUseCase).execute(userId);
    }
}
