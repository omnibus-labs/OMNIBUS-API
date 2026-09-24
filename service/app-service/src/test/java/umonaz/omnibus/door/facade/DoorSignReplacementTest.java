package umonaz.omnibus.door.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.command.DoorCommand;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.CurrentSign;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

/**
 * 문에 붙은 표지판을 요청 목록으로 갈아 끼우는지 확인한다.
 *
 * <p>표지판을 마지막 한 장까지 떼고 저장한 요청({@code "currentSign": []})이 표지판을 아예 보내지 않은 부분 수정과 똑같이 취급되던 자리다. 저장은 200 으로
 * 끝나는데 문에는 뗀 표지판이 그대로 남아 「지워지지 않는 표지판」으로 보고됐다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DoorFacade — 문 표지판 갈아 끼우기")
class DoorSignReplacementTest {

    @Mock
    private DoorDecorationService doorDecorationService;

    @Mock
    private DoorService doorService;

    @Mock
    private UserFacade userService;

    @Mock
    private RelationLoader relationLoader;

    @InjectMocks
    private DoorFacade doorFacade;

    private UUID userId;
    private Door door;
    private Sign 표지판A;
    private Sign 표지판B;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        door = Door.builder().id(UUID.randomUUID()).build();
        Users user = Users.builder().id(userId).build();
        user.setRelationShip(door, CurrentDoorDecoration.builder().door(door).build());

        표지판A = signNamed("표지판 A");
        표지판B = signNamed("표지판 B");

        문에_붙여_둔다(표지판A, 표지판B);

        given(userService.findUser(userId.toString())).willReturn(user);
        given(doorService.findDoor(door.getId().toString())).willReturn(door);
    }

    private Sign signNamed(final String name) {
        return Sign.builder().id(UUID.randomUUID()).name(name).build();
    }

    private void 문에_붙여_둔다(final Sign... signs) {
        CurrentDoorDecoration decoration = door.getCurrentDoorDecoration();
        decoration.setSigns(List.of(signs).stream()
                .map(sign -> CurrentSign.of(
                        sign, decoration, CurrentSignSetting.builder().build()))
                .collect(java.util.stream.Collectors.toList()));
    }

    private CurrentDoorDecoration 저장된_꾸미기() {
        ArgumentCaptor<Door> captor = ArgumentCaptor.forClass(Door.class);
        verify(doorService).updateDoor(captor.capture());
        return captor.getValue().getCurrentDoorDecoration();
    }

    private DoorCommand 표지판_요청(final Sign... signs) {
        return DoorCommand.builder()
                .currentSignParam(List.of(signs).stream()
                        .map(sign -> CurrentSignParam.builder()
                                .signId(sign.getId().toString())
                                .build())
                        .collect(java.util.stream.Collectors.toCollection(
                                java.util.LinkedHashSet<CurrentSignParam>::new)))
                .build();
    }

    @Test
    @DisplayName("빈 목록은 문에서 표지판을 모두 뗀다")
    void 빈_목록은_전부_뗀다() {
        doorFacade.patchMyDoor(표지판_요청(), userId.toString());

        assertThat(저장된_꾸미기().getSigns()).isEmpty();
    }

    /**
     * 빈 목록이면 카탈로그를 조회하지 않는다.
     *
     * <p>아이디가 하나도 없는 {@code in ()} 질의는 데이터베이스에 따라 문법 오류가 된다. 결과가 빈 목록인 것은 어느 쪽이든 같으니 아예 나가지 않게 한다.
     */
    @Test
    @DisplayName("빈 목록이면 카탈로그를 조회하지 않는다")
    void 빈_목록은_조회하지_않는다() {
        doorFacade.patchMyDoor(표지판_요청(), userId.toString());

        verify(doorDecorationService, never()).findDoorDecorations(anyCollection(), eq(Sign.class));
    }

    @Test
    @DisplayName("요청 목록에서 빠진 표지판은 문에서 사라진다")
    void 목록에서_빠진_표지판을_뗀다() {
        given(doorDecorationService.findDoorDecorations(anyCollection(), eq(Sign.class)))
                .willReturn(List.of(표지판A));

        doorFacade.patchMyDoor(표지판_요청(표지판A), userId.toString());

        assertThat(저장된_꾸미기().getSigns())
                .extracting(currentSign -> currentSign.getSign().getId())
                .containsExactly(표지판A.getId());
    }

    @Test
    @DisplayName("표지판을 보내지 않은 요청은 문에 붙은 표지판을 그대로 둔다")
    void 보내지_않으면_손대지_않는다() {
        doorFacade.patchMyDoor(DoorCommand.builder().build(), userId.toString());

        assertThat(저장된_꾸미기().getSigns())
                .extracting(currentSign -> currentSign.getSign().getId())
                .containsExactlyInAnyOrder(표지판A.getId(), 표지판B.getId());
    }

    @Test
    @DisplayName("표지판만 비우는 요청이 페인트·손잡이를 건드리지 않는다")
    void 표지판만_비운다() {
        doorFacade.patchMyDoor(표지판_요청(), userId.toString());

        verify(doorDecorationService, never()).findDoorDecoration(any(), any());
        assertThat(저장된_꾸미기().getHandle()).isNull();
        assertThat(저장된_꾸미기().getPaint()).isNull();
    }
}
