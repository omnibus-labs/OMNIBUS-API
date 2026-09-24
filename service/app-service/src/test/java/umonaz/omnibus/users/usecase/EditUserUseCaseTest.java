package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@ExtendWith(MockitoExtension.class)
@DisplayName("EditUserUseCase — 문 붙이기(attachDoorIfAbsent)")
class EditUserUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserSaver userSaver;

    @InjectMocks
    private EditUserUseCase editUserUseCase;

    private final UUID userId = UUID.randomUUID();

    @Test
    @DisplayName("잠그고 읽은 사용자에게 문이 없으면 문을 붙여 저장한다")
    void 문이_없으면_붙여_저장한다() {
        Users user = Users.builder().id(userId).build();
        Door door = Door.builder().build();
        given(userLoader.loadForUpdateById(userId)).willReturn(user);
        given(userSaver.execute(any(Users.class))).willAnswer(invocation -> invocation.getArgument(0));

        Users result = editUserUseCase.attachDoorIfAbsent(userId, door);

        then(userSaver).should().execute(user);
        assertThat(result.getDoor()).isSameAs(door);
        assertThat(door.getUser()).isSameAs(user);
    }

    @Test
    @DisplayName("잠그고 읽었을 때 다른 요청이 이미 문을 붙였으면 새 문을 버리고 저장하지 않는다 — 고아 문 방지")
    void 이미_문이_있으면_저장하지_않는다() {
        // 가입 직후 GET /api/mydoor 가 겹쳐 불려, 앞 요청이 문을 만들고 커밋한 뒤 이 요청이 잠금을 얻은 상황이다.
        Door existing = Door.builder().id(UUID.randomUUID()).build();
        Users user = Users.builder().id(userId).door(existing).build();
        given(userLoader.loadForUpdateById(userId)).willReturn(user);

        Users result = editUserUseCase.attachDoorIfAbsent(userId, Door.builder().build());

        then(userSaver).should(never()).execute(any());
        assertThat(result.getDoor()).isSameAs(existing);
    }

    @Test
    @DisplayName("사용자는 잠그고 읽는다 — 잠그지 않으면 겹친 요청이 서로 문이 없다고 보고 각자 만든다")
    void 사용자를_잠그고_읽는다() {
        given(userLoader.loadForUpdateById(userId))
                .willReturn(Users.builder().id(userId).build());
        given(userSaver.execute(any(Users.class))).willAnswer(invocation -> invocation.getArgument(0));

        editUserUseCase.attachDoorIfAbsent(userId, Door.builder().build());

        then(userLoader).should().loadForUpdateById(userId);
        then(userLoader).should(never()).loadById(any());
    }
}
