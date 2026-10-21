package umonaz.omnibus.users.domain.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.exception.BusinessException;
import umonaz.omnibus.users.exception.LockPasswordAttemptsExceededException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;

/** 민감 작업 전 본인 확인에 쓰는 앱 잠금 비밀번호(4자리) */
@Entity
@Table(
        name = "user_lock_passwords",
        schema = "omnibus",
        uniqueConstraints = @UniqueConstraint(name = "uk_user_lock_passwords_user", columnNames = "user_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
public class UserLockPassword extends BasicTime {

    /** 숫자 4자리. 요청 검증과 같은 규칙이다 */
    public static final String FORMAT = "^\\d{4}$";

    /** 이 횟수만큼 연속으로 틀리면 잠근다 */
    public static final int MAX_FAILED_ATTEMPTS = 5;

    /** 연속 실패 뒤 잠그는 시간 */
    public static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    private static final Pattern FORMAT_PATTERN = Pattern.compile(FORMAT);

    /** {bcrypt} 접두를 남겨 해시 방식을 바꿔도 기존 행을 읽을 수 있다 */
    private static final PasswordEncoder ENCODER = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_lock_password_id")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users user;

    @Getter(AccessLevel.NONE)
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    private UserLockPassword(final Users user, final String passwordHash) {
        this.user = user;
        this.passwordHash = passwordHash;
    }

    public static UserLockPassword register(final Users user, final String rawPassword) {
        return new UserLockPassword(Objects.requireNonNull(user), encode(rawPassword));
    }

    /** 잠겨 있으면 비밀번호와 무관하게 거부하고, 틀리면 실패를 세며, 맞으면 실패 기록을 지운다 */
    public void verify(final String rawPassword, final LocalDateTime now) {
        if (isLocked(now)) {
            throw new LockPasswordAttemptsExceededException();
        }
        if (!ENCODER.matches(rawPassword, passwordHash)) {
            throw recordFailure(now);
        }
        failedAttempts = 0;
        lockedUntil = null;
    }

    public void change(final String currentPassword, final String newPassword, final LocalDateTime now) {
        verify(currentPassword, now);
        passwordHash = encode(newPassword);
    }

    public boolean isLocked(final LocalDateTime now) {
        return Objects.nonNull(lockedUntil) && now.isBefore(lockedUntil);
    }

    private BusinessException recordFailure(final LocalDateTime now) {
        failedAttempts++;
        if (failedAttempts < MAX_FAILED_ATTEMPTS) {
            return new LockPasswordMismatchException();
        }
        failedAttempts = 0;
        lockedUntil = now.plus(LOCK_DURATION);
        return new LockPasswordAttemptsExceededException();
    }

    private static String encode(final String rawPassword) {
        if (Objects.isNull(rawPassword) || !FORMAT_PATTERN.matcher(rawPassword).matches()) {
            throw new IllegalArgumentException("잠금 비밀번호는 숫자 4자리여야 합니다.");
        }
        return ENCODER.encode(rawPassword);
    }
}
