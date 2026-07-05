package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@ExtendWith(MockitoExtension.class)
@DisplayName("EnrollUserUseCase")
class EnrollUserUseCaseTest {

    @Mock
    private UserLoader userLoader;

    @Mock
    private UserSaver userSaver;

    @InjectMocks
    private EnrollUserUseCase enrollUserUseCase;

    @Nested
    @DisplayName("enroll — 온보딩 (도어/방 생성)")
    class Enroll {

        @Test
        @DisplayName("도어가 없는 신규 사용자는 도어/방을 생성하고 저장한다")
        void enroll_newUser_createsAndSaves() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).build();
            Users savedUser = Users.builder()
                    .id(userId)
                    .door(Door.builder().id(UUID.randomUUID()).build())
                    .build();
            given(userLoader.loadById(userId)).willReturn(user);
            given(userSaver.execute(any(Users.class))).willReturn(savedUser);

            Users result = enrollUserUseCase.enroll(userId);

            then(userLoader).should().loadById(userId);
            then(userSaver).should().execute(user);
            assertThat(result.getDoor()).isNotNull();
        }

        @Test
        @DisplayName("이미 도어가 있는 사용자는 저장 없이 기존 사용자를 반환한다")
        void enroll_alreadyOnboarded_returnsWithoutSaving() {
            UUID userId = UUID.randomUUID();
            Door existingDoor = Door.builder().id(UUID.randomUUID()).build();
            Users user = Users.builder().id(userId).door(existingDoor).build();
            given(userLoader.loadById(userId)).willReturn(user);

            Users result = enrollUserUseCase.enroll(userId);

            then(userSaver).shouldHaveNoInteractions();
            assertThat(result.getDoor()).isEqualTo(existingDoor);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 요청 시 UserNotInvalidException 전파")
        void enroll_userNotFound_propagatesException() {
            UUID userId = UUID.randomUUID();
            given(userLoader.loadById(userId))
                    .willThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."));

            assertThatThrownBy(() -> enrollUserUseCase.enroll(userId))
                    .isInstanceOf(UserNotInvalidException.class);

            then(userSaver).shouldHaveNoInteractions();
        }
    }
}
