package umonaz.omnibus.auth.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.auth.domain.PepperCommand;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
import umonaz.omnibus.client.properties.NicePepperProperties;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.mapper.UserMapper;
import umonaz.omnibus.users.repository.UserRepository;

@DisplayName("NiceAuthFacade")
class NiceAuthFacadeTest {

    private static final String NAME = "홍길동";
    private static final String PHONE_NUMBER = "01012345678";

    private UserRepository userRepository;
    private UserMapper userMapper;
    private NiceAuthFacade niceAuthFacade;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userMapper = mock(UserMapper.class);
        niceAuthFacade = new NiceAuthFacade(
                userRepository,
                new NicePepperProperties("https://nice.example.com", "ci-pepper", "di-pepper"),
                userMapper);
    }

    private static NiceVerifiedUser verifiedUser(final String name, final String mobileNo) {
        return new NiceVerifiedUser(
                "requestno",
                "20260820000000",
                "sitecode",
                "responseno",
                "M",
                name,
                "utf8Name",
                "19900101",
                "1",
                "0",
                "SKT",
                mobileNo,
                "ci-value",
                "di-value",
                "receivedata",
                "0000");
    }

    private static Users registeredUser() {
        return Users.builder()
                .id(UUID.randomUUID())
                .name(NAME)
                .phoneNumber(PHONE_NUMBER)
                .userCode("M200123")
                .build();
    }

    @Nested
    @DisplayName("enroll — 가입 및 재인증")
    class Enroll {

        @Test
        @DisplayName("처음 보는 CI 면 신규 가입시킨다")
        void newCi_registersUser() {
            NiceVerifiedUser command = verifiedUser(NAME, PHONE_NUMBER);
            Users created = registeredUser();
            given(userRepository.findByCiHash(any())).willReturn(Optional.empty());
            given(userMapper.niceMap(any(NiceVerifiedUser.class), any(PepperCommand.class)))
                    .willReturn(created);
            given(userRepository.save(created)).willReturn(created);

            Users result = niceAuthFacade.enroll(command);

            assertThat(result).isSameAs(created);
            verify(userRepository).save(created);
        }

        @Test
        @DisplayName("가입된 CI 로 번호가 바뀌어 재인증하면 연락처를 갱신한다")
        void existingCi_phoneNumberChanged_syncs() {
            Users existing = registeredUser();
            UUID userId = existing.getId();
            given(userRepository.findByCiHash(any())).willReturn(Optional.of(existing));

            Users result = niceAuthFacade.enroll(verifiedUser(NAME, "01099998888"));

            assertThat(result.getPhoneNumber()).isEqualTo("01099998888");
            assertThat(result.getName()).isEqualTo(NAME);
            assertThat(result.getId()).isEqualTo(userId);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("가입된 CI 로 개명 후 재인증하면 이름을 갱신한다")
        void existingCi_nameChanged_syncs() {
            Users existing = registeredUser();
            given(userRepository.findByCiHash(any())).willReturn(Optional.of(existing));

            Users result = niceAuthFacade.enroll(verifiedUser("김철수", PHONE_NUMBER));

            assertThat(result.getName()).isEqualTo("김철수");
            assertThat(result.getPhoneNumber()).isEqualTo(PHONE_NUMBER);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("바뀐 값이 없으면 아무것도 건드리지 않는다")
        void existingCi_noChange_isNoOp() {
            Users existing = registeredUser();
            given(userRepository.findByCiHash(any())).willReturn(Optional.of(existing));

            Users result = niceAuthFacade.enroll(verifiedUser(NAME, PHONE_NUMBER));

            assertThat(result.getName()).isEqualTo(NAME);
            assertThat(result.getPhoneNumber()).isEqualTo(PHONE_NUMBER);
            verify(userMapper, never()).niceMap(any(), any());
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("고유번호는 재인증으로 바뀌지 않는다")
        void existingCi_userCodeIsImmutable() {
            Users existing = registeredUser();

            given(userRepository.findByCiHash(any())).willReturn(Optional.of(existing));

            Users result = niceAuthFacade.enroll(verifiedUser("김철수", "01099998888"));

            assertThat(result.getUserCode()).isEqualTo("M200123");
        }
    }
}
