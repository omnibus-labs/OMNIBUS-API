package umonaz.omnibus.data.usercode.repository;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;

/**
 * 고유번호 hold 저장소.
 *
 * <p>키를 세 벌 쓴다.
 *
 * <ul>
 *   <li>{@code usercode:slot:{PREFIX}:{SUFFIX}} → holdId. "이 번호는 예약됨" 을 나타내는 자리표. {@code SET NX} 로
 *       만들어 두 사용자가 같은 번호를 동시에 잡는 일을 막는다.
 *   <li>{@code usercode:hold:{holdId}} → 예약 내용. 확정 시 holdId 하나로 소유자와 대상 번호를 되찾기 위한 역인덱스.
 *   <li>{@code usercode:user:{userId}} → holdId. 사용자가 지금 무엇을 잡고 있는지. 재생성 때 이전 예약을 풀어 사용자 하나가 번호를
 *       여러 개 묶어두지 못하게 한다.
 * </ul>
 *
 * <p>세 키 모두 같은 TTL 을 쓴다. 만료된 예약을 지우는 배치가 필요 없고, 조회되지 않는다는 사실 자체가 만료를 뜻한다.
 *
 * <p>{@code @RedisHash} 대신 {@link StringRedisTemplate} 를 직접 쓴다. Spring Data Redis 저장소에는 "없을 때만 저장" 이
 * 없어 예약의 원자성을 만들 수 없기 때문이다.
 */
@Repository
@RequiredArgsConstructor
public class UserCodeHoldRedisRepository {

    private static final String SLOT_KEY_PREFIX = "usercode:slot:";
    private static final String HOLD_KEY_PREFIX = "usercode:hold:";
    private static final String USER_KEY_PREFIX = "usercode:user:";
    private static final String FIELD_DELIMITER = "|";

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 비어 있는 번호에만 hold 를 만든다.
     *
     * <p>자리표를 먼저 잡고 내용을 쓴다. 순서를 뒤집으면 자리표 선점에 실패한 요청이 남의 예약 내용을 덮어쓴다. 자리표만 남고 내용 쓰기가 실패하면 그 번호는 TTL
     * 동안 아무도 못 쓰지만, 10분 뒤 자동으로 풀린다.
     */
    public Optional<UserCodeHold> reserve(final UUID userId, final UserCode userCode) {
        final UUID holdId = UUID.randomUUID();
        final Boolean reserved =
                stringRedisTemplate.opsForValue().setIfAbsent(slotKey(userCode), holdId.toString(), UserCodeHold.TTL);

        if (!Boolean.TRUE.equals(reserved)) {
            return Optional.empty();
        }

        stringRedisTemplate.opsForValue().set(holdKey(holdId), serialize(userId, userCode), UserCodeHold.TTL);
        stringRedisTemplate.opsForValue().set(userKey(userId), holdId.toString(), UserCodeHold.TTL);

        return Optional.of(UserCodeHold.builder()
                .holdId(holdId)
                .userId(userId)
                .userCode(userCode)
                .expiresAt(OffsetDateTime.now().plus(UserCodeHold.TTL))
                .build());
    }

    public Optional<UserCodeHold> findById(final UUID holdId) {
        final String key = holdKey(holdId);
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(key))
                .map(payload -> deserialize(holdId, payload, remainingTtlSeconds(key)));
    }

    public Optional<UserCodeHold> findByUserId(final UUID userId) {
        return Optional.ofNullable(stringRedisTemplate.opsForValue().get(userKey(userId)))
                .map(UUID::fromString)
                .flatMap(this::findById);
    }

    /**
     * hold 와 그 hold 가 잡고 있던 자리표, 사용자 인덱스를 함께 지운다.
     *
     * <p>자리표와 사용자 인덱스는 내 holdId 를 가리킬 때만 지운다. 내 hold 가 만료된 뒤 다른 사용자가 같은 번호를 잡았거나 내가 이미 다음 번호를 잡았을 수
     * 있고, 그때 지우면 유효한 예약을 푸는 셈이 된다.
     */
    public void delete(final UserCodeHold hold) {
        stringRedisTemplate.delete(holdKey(hold.holdId()));
        deleteIfPointsTo(slotKey(hold.userCode()), hold.holdId());
        deleteIfPointsTo(userKey(hold.userId()), hold.holdId());
    }

    private void deleteIfPointsTo(final String key, final UUID holdId) {
        if (Objects.equals(stringRedisTemplate.opsForValue().get(key), holdId.toString())) {
            stringRedisTemplate.delete(key);
        }
    }

    private long remainingTtlSeconds(final String key) {
        final Long ttl = stringRedisTemplate.getExpire(key);
        return Objects.isNull(ttl) || ttl < 0 ? UserCodeHold.TTL.toSeconds() : ttl;
    }

    private String serialize(final UUID userId, final UserCode userCode) {
        return String.join(FIELD_DELIMITER, userId.toString(), userCode.prefix(), userCode.paddedSuffix());
    }

    private UserCodeHold deserialize(final UUID holdId, final String payload, final long remainingTtlSeconds) {
        final String[] fields = payload.split("\\" + FIELD_DELIMITER, -1);
        return UserCodeHold.builder()
                .holdId(holdId)
                .userId(UUID.fromString(fields[0]))
                .userCode(new UserCode(fields[1], UserCode.parseSuffix(fields[2])))
                .expiresAt(OffsetDateTime.now().plusSeconds(remainingTtlSeconds))
                .build();
    }

    private String slotKey(final UserCode userCode) {
        return SLOT_KEY_PREFIX + userCode.prefix() + ":" + userCode.paddedSuffix();
    }

    private String holdKey(final UUID holdId) {
        return HOLD_KEY_PREFIX + holdId;
    }

    private String userKey(final UUID userId) {
        return USER_KEY_PREFIX + userId;
    }
}
