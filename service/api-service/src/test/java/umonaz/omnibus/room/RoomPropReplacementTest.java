package umonaz.omnibus.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.usecase.GetInteriorUseCase;
import umonaz.omnibus.room.rdb.command.RoomCommand;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;
import umonaz.omnibus.users.usecase.GetUserForRoomUseCase;

/**
 * 방에 놓인 소품을 요청 목록으로 갈아 끼우는지 확인한다.
 *
 * <p>예전에는 {@code CurrentInterior} 가 받은 목록을 기존 컬렉션에 더하기만 했다. 그래서 소품을 치운 요청이 「남은 소품을 다시 붙이는」 요청이 되어, 치운
 * 소품이 방에 그대로 남았다. 저장은 200 으로 끝나 사용자에게는 삭제만 먹지 않는 것으로 보였다.
 *
 * <p>고아 제거는 컬렉션에서 빠진 행을 지운다. 그러니 여기서 확인할 것은 「컬렉션에 무엇이 남았는가」다.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RoomService — 방 소품 갈아 끼우기")
class RoomPropReplacementTest {

    @Mock
    private GetUserForRoomUseCase getUserUseCase;

    @Mock
    private GetInteriorUseCase getInteriorUseCase;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoomService roomService;

    private final UUID userId = UUID.randomUUID();

    private Room room;
    private Prop 러그;
    private Prop 스탠드;

    @BeforeEach
    void setUp() {
        room = Room.empty();
        Users.builder().id(userId).build().setRelationShip(room);

        러그 = propNamed("Rug");
        스탠드 = propNamed("Floor Lamp");
    }

    private Prop propNamed(final String name) {
        return Prop.builder().id(UUID.randomUUID()).name(name).build();
    }

    private void 방에_놓아_둔다(final Prop... props) {
        room.getCurrentInterior()
                .setRelationShip(List.of(props).stream()
                        .map(prop -> CurrentProp.of(
                                prop,
                                room.getCurrentInterior(),
                                CurrentPropParam.builder()
                                        .propId(prop.getId().toString())
                                        .build()
                                        .toEntity(prop)))
                        .toList());
    }

    private void 저장한다(final Prop... props) {
        List<UUID> ids = List.of(props).stream().map(Prop::getId).toList();
        if (!ids.isEmpty()) {
            given(getInteriorUseCase.execute(anyList(), eq(Prop.class))).willReturn(List.of(props));
        }
        given(getUserUseCase.execute(userId)).willReturn(room.getUser());

        roomService.patchRoom(
                RoomCommand.builder()
                        .currentPropParams(List.of(props).stream()
                                .map(prop -> CurrentPropParam.builder()
                                        .propId(prop.getId().toString())
                                        .build())
                                .collect(java.util.stream.Collectors.toCollection(
                                        java.util.LinkedHashSet<CurrentPropParam>::new)))
                        .build(),
                userId);
    }

    private Set<UUID> 방에_남은_소품() {
        return room.getCurrentInterior().getCurrentProps().stream()
                .map(currentProp -> currentProp.getId().getPropId())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    @DisplayName("요청 목록에서 빠진 소품은 방에서 사라진다")
    void 목록에서_빠진_소품을_치운다() {
        방에_놓아_둔다(러그, 스탠드);

        저장한다(러그);

        assertThat(방에_남은_소품()).containsExactly(러그.getId());
    }

    @Test
    @DisplayName("빈 목록은 방을 비운다 — 소품 하나를 마지막으로 치운 경우다")
    void 빈_목록은_전부_치운다() {
        방에_놓아_둔다(러그);

        저장한다();

        assertThat(방에_남은_소품()).isEmpty();
    }

    @Test
    @DisplayName("빈 목록이면 카탈로그를 조회하지 않는다")
    void 빈_목록은_조회하지_않는다() {
        방에_놓아_둔다(러그);

        저장한다();

        verify(getInteriorUseCase, never()).execute(anyList(), eq(Prop.class));
    }

    /**
     * 남는 소품은 방에 이미 있던 인스턴스를 그대로 쓴다.
     *
     * <p>같은 자리에 새 인스턴스를 넣으면 하이버네이트가 지웠다 다시 넣는 것으로 보아, 좌표만 옮긴 저장에도 삭제와 삽입이 나간다.
     */
    @Test
    @DisplayName("남는 소품은 있던 인스턴스를 그대로 쓰고 설정만 덮어쓴다")
    void 남는_소품은_설정만_바뀐다() {
        방에_놓아_둔다(러그, 스탠드);
        CurrentProp 원래_러그 = room.getCurrentInterior().getCurrentProps().stream()
                .filter(currentProp -> currentProp.getId().getPropId().equals(러그.getId()))
                .findFirst()
                .orElseThrow();

        given(getInteriorUseCase.execute(anyList(), eq(Prop.class))).willReturn(List.of(러그));
        given(getUserUseCase.execute(userId)).willReturn(room.getUser());

        roomService.patchRoom(
                RoomCommand.builder()
                        .currentPropParams(Set.of(CurrentPropParam.builder()
                                .propId(러그.getId().toString())
                                .settings(Map.of("isFlipped", true))
                                .build()))
                        .build(),
                userId);

        assertThat(room.getCurrentInterior().getCurrentProps()).containsExactly(원래_러그);
        assertThat(원래_러그.getSettings().getSettings()).containsEntry("isFlipped", true);
    }

    @Test
    @DisplayName("소품을 보내지 않은 요청은 방에 놓인 소품을 그대로 둔다")
    void 보내지_않으면_손대지_않는다() {
        방에_놓아_둔다(러그, 스탠드);
        given(getUserUseCase.execute(userId)).willReturn(room.getUser());

        roomService.patchRoom(RoomCommand.builder().build(), userId);

        assertThat(방에_남은_소품()).containsExactlyInAnyOrder(러그.getId(), 스탠드.getId());
    }
}
