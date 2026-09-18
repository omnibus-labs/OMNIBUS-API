package umonaz.omnibus.door;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.exception.DoorErrorCode;
import umonaz.omnibus.door.exception.DoorNotFoundException;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.door.repository.DoorRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

@ExtendWith(MockitoExtension.class)
@DisplayName("DoorService — 문 단건 조회(findDoor)")
class DoorFindTest {

    @Mock
    private DoorRepository doorRepository;

    @Mock
    private DoorLoader doorLoader;

    @InjectMocks
    private DoorService doorService;

    private final UUID doorId = UUID.randomUUID();

    @Test
    @DisplayName("주인이 있는 문은 그대로 돌려준다")
    void 주인이_있는_문() {
        Door door = Door.builder()
                .id(doorId)
                .user(Users.builder().id(UUID.randomUUID()).build())
                .build();
        given(doorRepository.findWithDetailsById(doorId)).willReturn(Optional.of(door));

        assertThat(doorService.findDoor(doorId.toString())).isSameAs(door);
    }

    @Test
    @DisplayName("주인이 없는 고아 문은 없는 문과 같이 DOOR-001 로 돌려보낸다 — 응답 조립에서 NPE(500)가 나지 않게")
    void 고아_문은_없는_문으로_본다() {
        given(doorRepository.findWithDetailsById(doorId))
                .willReturn(Optional.of(Door.builder().id(doorId).build()));

        assertThatThrownBy(() -> doorService.findDoor(doorId.toString()))
                .isInstanceOf(DoorNotFoundException.class)
                .extracting(exception -> ((DoorNotFoundException) exception).getErrorCode())
                .isEqualTo(DoorErrorCode.DOOR_NOT_FOUND);
    }

    @Test
    @DisplayName("없는 문은 DOOR-001 이다 — 고아 문과 같은 응답")
    void 없는_문() {
        given(doorRepository.findWithDetailsById(doorId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> doorService.findDoor(doorId.toString())).isInstanceOf(DoorNotFoundException.class);
    }
}
