package umonaz.omnibus.users.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.adapter.LockPasswordJpaLoader;
import umonaz.omnibus.users.adapter.LockPasswordJpaSaver;
import umonaz.omnibus.users.adapter.UserJpaLoader;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.LockPasswordAttemptsExceededException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;
import umonaz.omnibus.users.port.in.RegisterLockPasswordService;
import umonaz.omnibus.users.port.in.VerifyLockPasswordService;
import umonaz.omnibus.users.repository.UserRepository;

/** 틀린 시도가 예외로 끝나도 실패 횟수가 실제 트랜잭션에서 커밋되는지 확인한다 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({
    RegisterLockPasswordUseCase.class,
    VerifyLockPasswordUseCase.class,
    LockPasswordJpaLoader.class,
    LockPasswordJpaSaver.class,
    UserJpaLoader.class
})
@DisplayName("잠금 비밀번호 시도 제한 — 실제 트랜잭션")
class LockPasswordAttemptLimitIntegrationTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private RegisterLockPasswordService registerLockPasswordService;

    @Autowired
    private VerifyLockPasswordService verifyLockPasswordService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("연속 5회 틀리면 잠금이 커밋되어 다음 요청은 맞는 비밀번호여도 거부된다")
    void 실패_횟수가_커밋된다() {
        UUID userId = persistUser().getId();
        registerLockPasswordService.register(userId, "1234");

        IntStream.range(1, UserLockPassword.MAX_FAILED_ATTEMPTS)
                .forEach(i -> assertThatThrownBy(() -> verifyLockPasswordService.verify(userId, "0000"))
                        .isInstanceOf(LockPasswordMismatchException.class));
        assertThatThrownBy(() -> verifyLockPasswordService.verify(userId, "0000"))
                .isInstanceOf(LockPasswordAttemptsExceededException.class);

        assertThatThrownBy(() -> verifyLockPasswordService.verify(userId, "1234"))
                .isInstanceOf(LockPasswordAttemptsExceededException.class);
    }

    private Users persistUser() {
        return userRepository.save(Users.builder()
                .name("사용자")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .door(Door.builder().build())
                .build());
    }
}
